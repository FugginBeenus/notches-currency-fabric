package net.fugginbeenus.notchcurrency.economy.loan;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fugginbeenus.notchcurrency.api.CurrencyApi;
import net.fugginbeenus.notchcurrency.compat.Chat;
import net.fugginbeenus.notchcurrency.compat.Give;
import net.fugginbeenus.notchcurrency.compat.Msg;
import net.fugginbeenus.notchcurrency.compat.Net;
import net.fugginbeenus.notchcurrency.compat.Perms;
import net.fugginbeenus.notchcurrency.core.BalanceStore;
import net.fugginbeenus.notchcurrency.core.CurrencyText;
import net.fugginbeenus.notchcurrency.core.NotchCurrency;
import net.fugginbeenus.notchcurrency.economy.FactionBank;
import net.fugginbeenus.notchcurrency.economy.NpcBank;
import net.fugginbeenus.notchcurrency.economy.TransactionReason;
import net.fugginbeenus.notchcurrency.economy.Treasury;
import net.fugginbeenus.notchcurrency.economy.loan.LoanState.Application;
import net.fugginbeenus.notchcurrency.economy.npc.BankerTabs;
import net.fugginbeenus.notchcurrency.economy.npc.NpcRole;
import net.fugginbeenus.notchcurrency.entity.NotchNpcEntity;
import net.fugginbeenus.notchcurrency.item.LoanLetterItem;
import net.fugginbeenus.notchcurrency.mail.MailItem;
import net.fugginbeenus.notchcurrency.mail.MailManager;
import net.fugginbeenus.notchcurrency.mail.MailState;
import net.fugginbeenus.notchcurrency.net.NotchPackets;
import net.fugginbeenus.notchcurrency.npc.faction.Faction;
import net.fugginbeenus.notchcurrency.npc.faction.FactionState;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LoanApplications {

    public static final String PENDING = "pending", APPROVED = "approved", DECLINED = "declined",
            EXPIRED = "expired", LAPSED = "lapsed", COLLECTED = "collected", WITHDRAWN = "withdrawn",
            OFFERED = "offered", REFUSED = "refused", CLOSED = "closed";
    private static final long KEEP_TICKS = 30L * 24L * 60L * 60L * 20L;
    private static final long APPLY_WAIT_MS = 2L * 60L * 1000L;
    private static final java.util.Map<UUID, Long> LAST_APPLY = new java.util.HashMap<>();
    private static int sweep;

    private LoanApplications() {}

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(LoanApplications::tick);
    }

    public static int stateFor(MinecraftServer server, UUID player) {
        Application a = open(LoanState.get(server), player);
        if (a == null) return LoanScreenHandler.APP_NONE;
        if (PENDING.equals(a.status)) return LoanScreenHandler.APP_PENDING;
        return OFFERED.equals(a.status) ? LoanScreenHandler.APP_OFFERED : LoanScreenHandler.APP_APPROVED;
    }

    @Nullable
    private static Application open(LoanState state, UUID player) {
        for (Application a : state.apps()) {
            if (a.applicant.equals(player) && isOpen(a)) return a;
        }
        return null;
    }

    public static boolean apply(ServerPlayer sp, long amount, int days, String note, boolean fromBanker) {
        MinecraftServer server = sp.level().getServer();
        if (server == null) return false;
        if (!LoanManager.requestsOn()) {
            tell(sp, "Loan requests are off on this server.", ChatFormatting.RED);
            return false;
        }
        NotchNpcEntity banker = fromBanker ? BankerTabs.banker(sp) : null;
        if (fromBanker && banker == null) {
            tell(sp, "Go back to the Banker to send this.", ChatFormatting.RED);
            return false;
        }
        Faction lender = NpcBank.of(banker);
        LoanTerms terms = LoanTerms.of(banker);
        LoanState state = LoanState.get(server);
        if (amount <= 0 || amount > LoanTerms.MAX_LIMIT || days < 1 || days > LoanTerms.MAX_DAYS) {
            tell(sp, "Pick an amount and a number of days (1 to " + LoanTerms.MAX_DAYS + ").", ChatFormatting.RED);
            return false;
        }
        if (state.getDebt(sp.getUUID()) > 0) {
            tell(sp, "Pay off your loan before you ask for a new one.", ChatFormatting.RED);
            return false;
        }
        if (open(state, sp.getUUID()) != null) {
            tell(sp, "You already have an application or a loan letter waiting.", ChatFormatting.RED);
            return false;
        }
        if (lender != null && !FactionBank.isMember(sp, lender)) {
            tell(sp, "Only members of " + lender.displayName() + " can borrow here.", ChatFormatting.RED);
            return false;
        }
        if (amount <= terms.limit() && days <= terms.days()) {
            tell(sp, "That fits the normal terms here. Use Borrow instead.", ChatFormatting.YELLOW);
            return false;
        }
        long wait = waitLeft(sp.getUUID());
        if (wait > 0) {
            long secs = (wait + 999L) / 1000L;
            tell(sp, "You can send a new application in " + secs + (secs == 1 ? " second." : " seconds."),
                    ChatFormatting.RED);
            return false;
        }
        LAST_APPLY.put(sp.getUUID(), System.currentTimeMillis());
        Application app = new Application(UUID.randomUUID(), sp.getUUID(), sp.getName().getString(),
                lender == null ? "" : lender.id(), amount, days, terms.interest(), clean(note, 64),
                LoanManager.worldTime(server), PENDING);
        if (banker != null) app.banker = banker.getUUID();
        state.addApp(app);
        askLender(server, app, lender);
        tell(sp, "Your application went to " + LoanManager.lenderName(server, app.lender)
                + ". The answer comes by letter.", ChatFormatting.GREEN);
        return true;
    }

    private static void askLender(MinecraftServer server, Application app, @Nullable Faction lender) {
        UUID founder = lender == null ? null : lender.founder();
        if (founder != null) {
            send(server, app, LoanLetterItem.APPLICATION, founder);
            ServerPlayer f = server.getPlayerList().getPlayer(founder);
            if (f != null) alert(f, app);
            return;
        }
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (Perms.isAdmin(p, Perms.ECO)) alert(p, app);
        }
    }

    public static void followBanker(MinecraftServer server, NotchNpcEntity banker) {
        Faction lender = banker.getRole() == NpcRole.BANKER ? NpcBank.of(banker) : null;
        if (lender == null) return;
        LoanState state = LoanState.get(server);
        for (Application a : new ArrayList<>(state.apps())) {
            if (!PENDING.equals(a.status) || !banker.getUUID().equals(a.banker) || lender.id().equals(a.lender)
                    || !FactionState.get(server).isIn(a.applicant, lender.id())) continue;
            a.lender = lender.id();
            state.markDirtyPublic();
            ServerPlayer applicant = server.getPlayerList().getPlayer(a.applicant);
            if (applicant != null) {
                tell(applicant, "Your Banker works for " + NpcBank.name(lender)
                        + " now. Your loan application moved there too.", ChatFormatting.YELLOW);
            }
            askLender(server, a, lender);
        }
    }

    public static long waitLeft(UUID player) {
        Long last = LAST_APPLY.get(player);
        if (last == null) return 0L;
        long left = APPLY_WAIT_MS - (System.currentTimeMillis() - last);
        if (left <= 0) LAST_APPLY.remove(player);
        return Math.max(0L, left);
    }

    public static void closeLender(MinecraftServer server, String lenderId, String heir) {
        if (lenderId == null || lenderId.isEmpty()) return;
        LoanState state = LoanState.get(server);
        long now = LoanManager.worldTime(server);
        for (Application a : new ArrayList<>(state.apps())) {
            if (!lenderId.equals(a.lender) || !isOpen(a)) continue;
            release(server, a);
            a.status = CLOSED;
            a.decidedAt = now;
            send(server, a, LoanLetterItem.CLOSED, a.applicant);
        }
        state.moveLender(lenderId, heir);
        state.markDirtyPublic();
    }

    public static void withdraw(ServerPlayer sp) {
        MinecraftServer server = sp.level().getServer();
        if (server == null) return;
        LoanState state = LoanState.get(server);
        Application a = open(state, sp.getUUID());
        if (a == null || !PENDING.equals(a.status)) {
            tell(sp, "You have no application waiting.", ChatFormatting.GRAY);
            return;
        }
        a.status = WITHDRAWN;
        a.decidedAt = LoanManager.worldTime(server);
        a.outKind = "";
        a.outTo = null;
        state.markDirtyPublic();
        tell(sp, "You took your application back.", ChatFormatting.YELLOW);
    }

    public static boolean mayDecide(ServerPlayer sp, Application app) {
        MinecraftServer server = sp.level().getServer();
        Faction lender = server == null ? null : LoanManager.lender(server, app.lender);
        if (lender != null) return FactionBank.canWithdraw(sp, lender);
        return Perms.isAdmin(sp, Perms.ECO);
    }

    private static boolean isOpen(Application a) {
        return PENDING.equals(a.status) || APPROVED.equals(a.status) || OFFERED.equals(a.status);
    }

    public static void decide(ServerPlayer sp, UUID id, boolean approve, String message, long amount, int days,
                              int interest) {
        MinecraftServer server = sp.level().getServer();
        if (server == null) return;
        LoanState state = LoanState.get(server);
        Application app = state.app(id);
        if (app == null || !PENDING.equals(app.status)) {
            tell(sp, "That application was already answered.", ChatFormatting.GRAY);
            return;
        }
        if (!mayDecide(sp, app)) {
            tell(sp, "Only the lender can answer this application.", ChatFormatting.RED);
            return;
        }
        Faction lender = LoanManager.lender(server, app.lender);
        if (!app.lender.isEmpty() && lender == null) {
            tell(sp, "That bank is gone.", ChatFormatting.RED);
            return;
        }
        boolean offer = approve && (amount != app.amount || days != app.days || interest != app.interest);
        if (offer && (amount <= 0 || amount > LoanTerms.MAX_LIMIT || days < 1 || days > LoanTerms.MAX_DAYS
                || interest < 0 || interest > 100)) {
            tell(sp, "Pick an amount, 1 to " + LoanTerms.MAX_DAYS + " days, and 0 to 100% interest.", ChatFormatting.RED);
            return;
        }
        long pay = offer ? amount : app.amount;
        if (approve && !hold(server, app, lender, pay)) {
            tell(sp, capital(LoanManager.lenderName(server, app.lender)) + " does not have "
                    + pay + " " + CurrencyText.word() + " to lend right now.", ChatFormatting.RED);
            return;
        }
        app.reply = clean(message, 120);
        app.decidedBy = sp.getName().getString();
        if (offer) {
            app.offerAmount = amount;
            app.offerDays = days;
            app.offerInterest = interest;
            app.status = OFFERED;
            app.decidedAt = LoanManager.worldTime(server);
            send(server, app, LoanLetterItem.OFFER, app.applicant);
            tell(sp, "You sent " + app.applicantName + " an offer. The coins are set aside until they answer.",
                    ChatFormatting.GREEN);
            ServerPlayer applicant = server.getPlayerList().getPlayer(app.applicant);
            if (applicant != null) {
                tell(applicant, "You got a loan offer! Open the letter in your mail to answer it.", ChatFormatting.GREEN);
            }
        } else if (approve) {
            app.status = APPROVED;
            app.decidedAt = LoanManager.worldTime(server);
            send(server, app, LoanLetterItem.APPROVED, app.applicant);
            tell(sp, "You approved " + app.applicantName + "'s loan. The coins are set aside until they collect.",
                    ChatFormatting.GREEN);
            ServerPlayer applicant = server.getPlayerList().getPlayer(app.applicant);
            if (applicant != null) {
                tell(applicant, "Your loan was approved! Open the letter in your mail to collect it.", ChatFormatting.GREEN);
            }
        } else {
            app.status = DECLINED;
            app.decidedAt = LoanManager.worldTime(server);
            send(server, app, LoanLetterItem.DECLINED, app.applicant);
            tell(sp, "You declined " + app.applicantName + "'s application.", ChatFormatting.YELLOW);
            ServerPlayer applicant = server.getPlayerList().getPlayer(app.applicant);
            if (applicant != null) tell(applicant, "Your loan application was declined. The letter says why.", ChatFormatting.YELLOW);
        }
        removeLetters(sp, LoanLetterItem.APPLICATION, app.id);
        state.markDirtyPublic();
    }

    public static void useLetter(ServerPlayer sp, ItemStack letter) {
        MinecraftServer server = sp.level().getServer();
        if (server == null) return;
        LoanState state = LoanState.get(server);
        UUID id = LoanLetterItem.app(letter);
        Application app = id == null ? null : state.app(id);
        String kind = LoanLetterItem.kind(letter);
        if (LoanLetterItem.APPLICATION.equals(kind)) {
            if (app == null) tell(sp, "This application is gone.", ChatFormatting.GRAY);
            else sendView(sp, app);
            if (app == null || !PENDING.equals(app.status)) removeLetters(sp, kind, id);
            return;
        }
        if (LoanLetterItem.APPROVED.equals(kind)) {
            if (collect(sp, state, app)) removeLetters(sp, kind, id);
            return;
        }
        if (LoanLetterItem.OFFER.equals(kind)) {
            if (app == null || (!OFFERED.equals(app.status) && !COLLECTED.equals(app.status) && !REFUSED.equals(app.status))) {
                tell(sp, "This loan offer has ended.", ChatFormatting.GRAY);
                removeLetters(sp, kind, id);
            } else if (!app.applicant.equals(sp.getUUID())) {
                tell(sp, "This letter is for " + app.applicantName + ".", ChatFormatting.RED);
            } else if (!OFFERED.equals(app.status)) {
                tell(sp, "You already answered this offer.", ChatFormatting.GRAY);
                removeLetters(sp, kind, id);
            } else {
                sendView(sp, app);
            }
            return;
        }
        for (String line : LoanLetterItem.lines(letter)) Msg.chat(sp, Component.literal(line).withStyle(ChatFormatting.GRAY));
    }

    private static boolean collect(ServerPlayer sp, LoanState state, @Nullable Application app) {
        if (app == null) {
            tell(sp, "This loan offer has ended.", ChatFormatting.GRAY);
            return true;
        }
        if (!app.applicant.equals(sp.getUUID())) {
            tell(sp, "This letter is for " + app.applicantName + ".", ChatFormatting.RED);
            return false;
        }
        if (COLLECTED.equals(app.status)) {
            tell(sp, "You already collected this loan.", ChatFormatting.GRAY);
            return true;
        }
        if (!APPROVED.equals(app.status)) {
            tell(sp, "This loan offer has ended.", ChatFormatting.GRAY);
            return true;
        }
        if (state.getDebt(sp.getUUID()) > 0) {
            tell(sp, "Pay off your other loan first, then open this letter again.", ChatFormatting.RED);
            return false;
        }
        payOut(sp, state, app);
        return true;
    }

    public static void answerOffer(ServerPlayer sp, UUID id, boolean accept) {
        MinecraftServer server = sp.level().getServer();
        if (server == null) return;
        LoanState state = LoanState.get(server);
        Application app = state.app(id);
        if (app == null || !OFFERED.equals(app.status)) {
            tell(sp, "This loan offer has ended.", ChatFormatting.GRAY);
            return;
        }
        if (!app.applicant.equals(sp.getUUID())) {
            tell(sp, "This offer is for " + app.applicantName + ".", ChatFormatting.RED);
            return;
        }
        if (accept) {
            if (state.getDebt(sp.getUUID()) > 0) {
                tell(sp, "Pay off your other loan first, then answer again.", ChatFormatting.RED);
                return;
            }
            payOut(sp, state, app);
            tellLenders(server, app, app.applicantName + " took your loan offer.", ChatFormatting.GREEN);
        } else {
            release(server, app);
            app.status = REFUSED;
            app.decidedAt = LoanManager.worldTime(server);
            state.markDirtyPublic();
            tell(sp, "You turned down the offer. The coins went back to "
                    + LoanManager.lenderName(server, app.lender) + ".", ChatFormatting.YELLOW);
            tellLenders(server, app, app.applicantName + " turned down your loan offer. The coins went back.",
                    ChatFormatting.YELLOW);
        }
        removeLetters(sp, LoanLetterItem.OFFER, app.id);
    }

    private static void payOut(ServerPlayer sp, LoanState state, Application app) {
        MinecraftServer server = sp.level().getServer();
        TransactionReason reason = !app.lender.isEmpty() ? TransactionReason.FACTION
                : app.held ? TransactionReason.TREASURY : TransactionReason.FAUCET;
        long amount = app.payAmount();
        int days = app.payDays();
        CurrencyApi.deposit(sp, amount, reason, "loan from " + LoanManager.lenderName(server, app.lender));
        LoanManager.startLoan(server, sp.getUUID(), amount, days, app.lender, app.payInterest());
        app.status = COLLECTED;
        app.held = false;
        state.markDirtyPublic();
        sp.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8F, 1.0F);
        Msg.chat(sp, Component.literal("You collected ").withStyle(ChatFormatting.GREEN)
                .append(NotchCurrency.coins(amount))
                .append(Component.literal(". Your loan is due in " + days + " days.").withStyle(ChatFormatting.GREEN)));
    }

    private static void removeLetters(ServerPlayer sp, String kind, @Nullable UUID id) {
        var inv = sp.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (isLetter(inv.getItem(i), kind, id)) inv.setItem(i, ItemStack.EMPTY);
        }
        MailState mail = MailState.get(sp.level().getServer());
        for (MailItem item : mail.inbox(sp.getUUID())) {
            if (item.contents().size() == 1 && isLetter(item.contents().get(0), kind, id)) {
                mail.take(sp.getUUID(), item.id());
            }
        }
    }

    private static boolean isLetter(ItemStack stack, String kind, @Nullable UUID id) {
        return stack.getItem() instanceof LoanLetterItem && kind.equals(LoanLetterItem.kind(stack))
                && java.util.Objects.equals(id, LoanLetterItem.app(stack));
    }

    private static void tellLenders(MinecraftServer server, Application app, String text, ChatFormatting color) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!p.getUUID().equals(app.applicant) && mayDecide(p, app)) tell(p, text, color);
        }
    }

    public static void openList(ServerPlayer sp) {
        MinecraftServer server = sp.level().getServer();
        if (server == null) return;
        List<Application> mine = waitingFor(sp);
        if (mine.isEmpty()) {
            tell(sp, "No loan applications are waiting for you.", ChatFormatting.GRAY);
            return;
        }
        FriendlyByteBuf buf = Net.buf();
        buf.writeVarInt(mine.size());
        for (Application a : mine) {
            buf.writeUUID(a.id);
            buf.writeUtf(a.applicantName);
            buf.writeVarLong(a.amount);
            buf.writeVarInt(a.days);
            buf.writeUtf(LoanManager.lenderName(server, a.lender));
        }
        Net.sendToClient(sp, NotchPackets.LOAN_APPS, buf);
    }

    public static void openApp(ServerPlayer sp, UUID id) {
        MinecraftServer server = sp.level().getServer();
        Application app = server == null ? null : LoanState.get(server).app(id);
        if (app == null) {
            tell(sp, "That application is gone.", ChatFormatting.GRAY);
            return;
        }
        if (!mayDecide(sp, app) && !app.applicant.equals(sp.getUUID())) {
            tell(sp, "That application is not yours to answer.", ChatFormatting.RED);
            return;
        }
        sendView(sp, app);
    }

    private static void sendView(ServerPlayer sp, Application app) {
        MinecraftServer server = sp.level().getServer();
        FriendlyByteBuf buf = Net.buf();
        buf.writeUUID(app.id);
        buf.writeUtf(app.applicantName);
        buf.writeVarLong(app.amount);
        buf.writeVarInt(app.days);
        buf.writeVarInt(app.interest);
        buf.writeUtf(app.note);
        buf.writeUtf(LoanManager.lenderName(server, app.lender));
        buf.writeUtf(app.status);
        buf.writeBoolean(PENDING.equals(app.status) && mayDecide(sp, app));
        buf.writeVarLong(app.offerAmount);
        buf.writeVarInt(app.offerDays);
        buf.writeVarInt(app.offerInterest);
        buf.writeUtf(app.reply);
        buf.writeBoolean(OFFERED.equals(app.status) && app.applicant.equals(sp.getUUID()));
        Net.sendToClient(sp, NotchPackets.LOAN_APP_VIEW, buf);
    }

    private static List<Application> waitingFor(ServerPlayer sp) {
        MinecraftServer server = sp.level().getServer();
        List<Application> out = new ArrayList<>();
        if (server == null) return out;
        for (Application a : LoanState.get(server).apps()) {
            if (PENDING.equals(a.status) && mayDecide(sp, a)) out.add(a);
        }
        return out;
    }

    public static int waitingCount(ServerPlayer sp) {
        return waitingFor(sp).size();
    }

    public static void onJoin(ServerPlayer sp) {
        MinecraftServer server = sp.level().getServer();
        if (server == null) return;
        for (Application a : LoanState.get(server).apps()) {
            if (sp.getUUID().equals(a.outTo)) deliver(server, a);
        }
        int n = waitingCount(sp);
        if (n > 0) {
            Msg.chat(sp, Component.literal(n + (n == 1 ? " loan application is" : " loan applications are")
                            + " waiting. ").withStyle(ChatFormatting.AQUA)
                    .append(Component.literal("[Review]").setStyle(Style.EMPTY.withColor(ChatFormatting.GREEN)
                            .withBold(true).withClickEvent(Chat.runCommand("/loan requests")))));
        }
    }

    private static void tick(MinecraftServer server) {
        if (++sweep < 200) return;
        sweep = 0;
        LoanState state = LoanState.get(server);
        if (state.apps().isEmpty()) return;
        long now = LoanManager.worldTime(server);
        List<UUID> drop = new ArrayList<>();
        for (Application a : new ArrayList<>(state.apps())) {
            if (PENDING.equals(a.status) && now - a.created > LoanManager.requestTicks()) {
                a.status = EXPIRED;
                a.decidedAt = now;
                send(server, a, LoanLetterItem.EXPIRED, a.applicant);
                state.markDirtyPublic();
            } else if ((APPROVED.equals(a.status) && now - a.decidedAt > LoanManager.collectTicks())
                    || (OFFERED.equals(a.status) && now - a.decidedAt > LoanManager.requestTicks())) {
                release(server, a);
                a.status = LAPSED;
                send(server, a, LoanLetterItem.LAPSED, a.applicant);
                state.markDirtyPublic();
            }
            if (a.outTo != null && !a.outKind.isEmpty() && server.getPlayerList().getPlayer(a.outTo) != null) {
                deliver(server, a);
            }
            boolean finished = !isOpen(a);
            if (finished && a.outKind.isEmpty() && now - Math.max(a.created, a.decidedAt) > KEEP_TICKS) drop.add(a.id);
        }
        if (!drop.isEmpty()) state.removeApps(drop);
    }

    private static boolean hold(MinecraftServer server, Application app, @Nullable Faction lender, long amount) {
        if (lender != null) {
            if (!FactionBank.hold(server, lender, amount, "loan for " + app.applicantName)) return false;
            app.held = true;
            return true;
        }
        if (LoanManager.needsTreasury()) {
            if (Treasury.balance(server) < amount) return false;
            BalanceStore.add(server, Treasury.ID, -amount, TransactionReason.TREASURY, "loan for " + app.applicantName);
            app.held = true;
            return true;
        }
        app.held = false;
        return true;
    }

    private static void release(MinecraftServer server, Application app) {
        if (!app.held) return;
        if (!app.lender.isEmpty()) {
            FactionBank.giveBack(server, app.lender, app.payAmount(), "loan not collected");
        } else {
            BalanceStore.add(server, Treasury.ID, app.payAmount(), TransactionReason.TREASURY, "loan not collected");
        }
        app.held = false;
    }

    private static void send(MinecraftServer server, Application app, String kind, UUID to) {
        app.outKind = kind;
        app.outTo = to;
        deliver(server, app);
    }

    private static void deliver(MinecraftServer server, Application app) {
        if (app.outKind.isEmpty() || app.outTo == null) return;
        ItemStack letter = letterFor(server, app, app.outKind, app.outTo);
        String sender = app.lender.isEmpty() ? "Bank" : capital(LoanManager.lenderName(server, app.lender).replaceFirst("^the ", ""));
        boolean ok = MailManager.post(server, app.outTo, MailItem.parcel(sender, LoanLetterItem.title(letter), letter));
        if (!ok) {
            ServerPlayer p = server.getPlayerList().getPlayer(app.outTo);
            if (p != null) {
                if (!p.getInventory().add(letter)) Give.drop(p, letter);
                ok = true;
            }
        }
        if (ok) {
            app.outKind = "";
            app.outTo = null;
        }
        LoanState.get(server).markDirtyPublic();
    }

    private static ItemStack letterFor(MinecraftServer server, Application app, String kind, UUID to) {
        String coins = CurrencyText.word();
        String lender = LoanManager.lenderName(server, app.lender);
        String asked = app.amount + " " + coins + " for " + app.days + " days";
        List<String> lines = new ArrayList<>();
        String title;
        long inside = 0;
        switch (kind) {
            case LoanLetterItem.APPLICATION -> {
                title = "Loan Application";
                lines.add("From " + app.applicantName);
                lines.add(asked);
                lines.add("Interest: " + app.interest + "% per cycle");
                if (!app.note.isEmpty()) lines.add("\"" + app.note + "\"");
            }
            case LoanLetterItem.APPROVED -> {
                title = "Loan Approved";
                lines.add("From " + lender);
                lines.add(asked);
                lines.add("Interest: " + app.interest + "% per cycle");
                if (!app.reply.isEmpty()) lines.add("\"" + app.reply + "\"");
                lines.add("The loan starts when you open this.");
                inside = app.amount;
            }
            case LoanLetterItem.OFFER -> {
                title = "Loan Offer";
                lines.add("From " + lender);
                lines.add("You asked for " + asked);
                lines.add("Offer: " + app.offerAmount + " " + coins + " for " + app.offerDays + " days");
                lines.add("Interest: " + app.offerInterest + "% per cycle");
                if (!app.reply.isEmpty()) lines.add("\"" + app.reply + "\"");
                lines.add("The loan starts if you accept.");
                inside = app.offerAmount;
            }
            case LoanLetterItem.DECLINED -> {
                title = "Loan Declined";
                lines.add("From " + lender);
                lines.add("You asked for " + asked);
                lines.add(app.reply.isEmpty() ? "No reason was given." : "\"" + app.reply + "\"");
            }
            case LoanLetterItem.EXPIRED -> {
                title = "Loan Request Ended";
                lines.add("Nobody answered in time.");
                lines.add("You asked " + lender + " for " + asked);
            }
            case LoanLetterItem.CLOSED -> {
                title = "Loan Request Ended";
                lines.add("The bank you asked has closed.");
                lines.add("You asked for " + asked);
                lines.add("No loan started, so you owe nothing.");
            }
            default -> {
                title = "Loan Offer Ended";
                lines.add(app.offered() ? "The offer was not answered in time." : "The approved loan was not collected in time.");
                lines.add("The coins went back to " + lender + ".");
            }
        }
        return LoanLetterItem.create(kind, app.id, to, title, lines, inside);
    }

    private static void alert(ServerPlayer to, Application app) {
        Msg.chat(to, Component.literal("Loan application from " + app.applicantName + ": ").withStyle(ChatFormatting.AQUA)
                .append(NotchCurrency.coins(app.amount))
                .append(Component.literal(" for " + app.days + " days. ").withStyle(ChatFormatting.AQUA))
                .append(Component.literal("[Review]").setStyle(Style.EMPTY.withColor(ChatFormatting.GREEN)
                        .withBold(true).withClickEvent(Chat.runCommand("/loan review " + app.id)))));
    }

    private static String clean(String text, int max) {
        String s = text == null ? "" : text.replaceAll("[\\p{Cntrl}§]", "").trim();
        return s.length() > max ? s.substring(0, max) : s;
    }

    private static String capital(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static void tell(ServerPlayer sp, String text, ChatFormatting color) {
        Msg.chat(sp, Component.literal(text).withStyle(color));
    }
}
