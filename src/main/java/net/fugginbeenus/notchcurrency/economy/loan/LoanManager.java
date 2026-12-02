package net.fugginbeenus.notchcurrency.economy.loan;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fugginbeenus.notchcurrency.api.CurrencyApi;
import net.fugginbeenus.notchcurrency.config.NotchConfig;
import net.fugginbeenus.notchcurrency.core.BalanceStore;
import net.fugginbeenus.notchcurrency.core.NotchCurrency;
import net.fugginbeenus.notchcurrency.economy.FactionBank;
import net.fugginbeenus.notchcurrency.economy.NpcBank;
import net.fugginbeenus.notchcurrency.economy.TransactionReason;
import net.fugginbeenus.notchcurrency.npc.faction.Faction;
import net.fugginbeenus.notchcurrency.npc.faction.FactionState;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

public final class LoanManager {

    private static final long TICKS_PER_DAY = 24L * 60L * 60L * 20L;

    private static boolean enabled = false;
    private static long maxDebt = 10_000L;
    private static int interestPercent = 5;
    private static long intervalTicks = 1440L * 60L * 20L;
    private static boolean autoCollect = true;
    private static long termTicks = 7L * TICKS_PER_DAY;
    private static int termDays = 7;
    private static int lateFeePercent = 10;
    private static int overdueInterestPercent = 20;
    private static int debtCeilingMultiplier = 3;
    private static boolean needsTreasury = false;

    private static long tickAccum = 0;

    private LoanManager() {}

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(LoanManager::tick);
    }

    public static void applyConfig(NotchConfig cfg) {
        NotchConfig.Loan l = cfg.loan;
        enabled = l.enabled;
        maxDebt = Math.max(0L, l.maxDebt);
        interestPercent = Math.max(0, l.interestPercentPerCycle);
        intervalTicks = Math.max(1L, (long) l.intervalMinutes) * 60L * 20L;
        autoCollect = l.autoCollect;
        termDays = Math.max(1, l.termDays);
        termTicks = (long) termDays * TICKS_PER_DAY;
        lateFeePercent = Math.max(0, l.lateFeePercent);
        overdueInterestPercent = Math.max(0, l.overdueInterestPercent);
        debtCeilingMultiplier = Math.max(0, l.debtCeilingMultiplier);
        needsTreasury = l.needsTreasury;
    }

    public static long debtCeiling() {
        if (debtCeilingMultiplier <= 0 || maxDebt <= 0) return 0L;
        return maxDebt > Long.MAX_VALUE / debtCeilingMultiplier
                ? Long.MAX_VALUE
                : maxDebt * debtCeilingMultiplier;
    }

    public static boolean isEnabled() { return enabled; }
    public static long getMaxDebt() { return maxDebt; }
    public static int getInterestPercent() { return interestPercent; }
    public static int getTermDays() { return termDays; }

    public static void openScreen(ServerPlayer sp) {
        openScreen(sp, null);
    }

    public static void openScreen(ServerPlayer sp, @Nullable Faction lender) {
        String id = lender == null ? "" : lender.id();
        sp.openMenu(new SimpleMenuProvider(
                (containerId, inv, p) -> new LoanScreenHandler(containerId, inv, id),
                Component.literal("Loans")));
    }

    @Nullable
    public static Faction lender(MinecraftServer server, String lenderId) {
        return lenderId == null || lenderId.isEmpty() ? null : FactionState.get(server).get(lenderId);
    }

    public static String lenderName(MinecraftServer server, String lenderId) {
        Faction f = lender(server, lenderId);
        return f == null ? "the server" : NpcBank.name(f);
    }

    public static void borrow(ServerPlayer player, long amount) {
        borrow(player, amount, null);
    }

    public static void borrow(ServerPlayer player, long amount, @Nullable Faction lender) {
        MinecraftServer server = player.level().getServer();
        if (server == null) return;
        if (!enabled) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("Loans aren't available right now.").withStyle(ChatFormatting.RED));
            return;
        }
        if (amount <= 0) return;

        LoanState state = LoanState.get(server);
        long debt = state.getDebt(player.getUUID());
        String lenderId = lender == null ? "" : lender.id();
        String owedTo = state.lenderOf(player.getUUID());
        if (debt > 0 && !owedTo.equals(lenderId)) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("You already owe "
                    + lenderName(server, owedTo) + ". Pay that loan off first.").withStyle(ChatFormatting.RED));
            return;
        }
        if (lender != null && !FactionBank.enabled()) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("Faction banks are off on this server.").withStyle(ChatFormatting.RED));
            return;
        }
        if (lender != null && !FactionBank.isMember(player, lender)) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("Only members of "
                    + lender.displayName() + " can borrow from its bank.").withStyle(ChatFormatting.RED));
            return;
        }
        if (debt + amount > maxDebt) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("That exceeds your borrowing limit of ").withStyle(ChatFormatting.RED)
                    .append(NotchCurrency.coins(maxDebt))
                    .append(Component.literal(" (you owe ").withStyle(ChatFormatting.RED))
                    .append(NotchCurrency.coins(debt))
                    .append(Component.literal(").").withStyle(ChatFormatting.RED)));
            return;
        }

        if (lender != null) {
            if (!NpcBank.take(server, lender, amount, "loan to " + player.getName().getString())) {
                long left = FactionBank.balance(server, lender);
                String bank = "The " + NpcBank.name(lender).substring(4);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player, left > 0
                        ? Component.literal(bank + " can't lend that much right now. It can lend up to ").withStyle(ChatFormatting.RED)
                                .append(NotchCurrency.coins(left))
                                .append(Component.literal(".").withStyle(ChatFormatting.RED))
                        : Component.literal(bank + " has nothing to lend right now.").withStyle(ChatFormatting.RED));
                return;
            }
            CurrencyApi.deposit(player, amount, TransactionReason.FACTION, "loan from " + lender.displayName());
        } else if (needsTreasury && net.fugginbeenus.notchcurrency.config.NotchConfigIO.get().treasury.enabled) {
            if (!net.fugginbeenus.notchcurrency.economy.Treasury.pay(player, amount, "loan borrow")) {
                long left = net.fugginbeenus.notchcurrency.economy.Treasury.balance(server);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player, left > 0
                        ? Component.literal("The bank can't lend that much right now. It can lend up to ").withStyle(ChatFormatting.RED)
                                .append(NotchCurrency.coins(left))
                                .append(Component.literal(".").withStyle(ChatFormatting.RED))
                        : Component.literal("The bank has nothing to lend right now.").withStyle(ChatFormatting.RED));
                return;
            }
        } else {
            CurrencyApi.deposit(player, amount, TransactionReason.FAUCET, "loan borrow");
        }
        state.borrow(player.getUUID(), amount, worldTime(server) + termTicks, lenderId);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("Borrowed ").withStyle(ChatFormatting.GREEN)
                .append(NotchCurrency.coins(amount))
                .append(Component.literal(lender == null ? "" : " from " + NpcBank.name(lender)).withStyle(ChatFormatting.GREEN))
                .append(Component.literal(". You owe ").withStyle(ChatFormatting.GREEN))
                .append(NotchCurrency.coins(debt + amount))
                .append(Component.literal(", due in " + termDays + " days.").withStyle(ChatFormatting.GRAY)));
    }

    public static void repay(ServerPlayer player, long amount) {
        MinecraftServer server = player.level().getServer();
        if (server == null) return;
        LoanState state = LoanState.get(server);
        long debt = state.getDebt(player.getUUID());
        if (debt <= 0) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("You have no loan to repay.").withStyle(ChatFormatting.GRAY));
            return;
        }
        long want = amount <= 0 ? debt : amount;
        long pay = Math.min(Math.min(want, debt), CurrencyApi.getBalance(player));
        if (pay <= 0) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("You don't have " + net.fugginbeenus.notchcurrency.core.CurrencyText.word() + " to repay with.").withStyle(ChatFormatting.RED));
            return;
        }
        Faction owedTo = lender(server, state.lenderOf(player.getUUID()));
        if (owedTo != null) {
            CurrencyApi.withdraw(player, pay, TransactionReason.FACTION, "loan repay to " + owedTo.displayName());
            NpcBank.put(server, owedTo, pay, "loan repaid by " + player.getName().getString());
        } else {
            CurrencyApi.withdraw(player, pay, TransactionReason.SINK, "loan repay");
        }
        state.setDebt(player.getUUID(), debt - pay);
        long left = debt - pay;
        net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("Repaid ").withStyle(ChatFormatting.GREEN)
                .append(NotchCurrency.coins(pay))
                .append(Component.literal(left > 0 ? ". Remaining debt: " : ". Loan paid off!").withStyle(ChatFormatting.GREEN))
                .append(left > 0 ? NotchCurrency.coins(left) : Component.empty()));
    }

    private static void tick(MinecraftServer server) {
        if (!enabled) return;
        if (++tickAccum < intervalTicks) return;
        tickAccum = 0;

        long now = worldTime(server);
        LoanState state = LoanState.get(server);
        for (Map.Entry<UUID, LoanState.Loan> e : state.snapshot().entrySet()) {
            UUID id = e.getKey();
            LoanState.Loan loan = e.getValue();
            if (loan.debt <= 0) continue;

            if (autoCollect) {
                long bal = BalanceStore.get(server, id);
                long collect = Math.min(bal, loan.debt);
                if (collect > 0) {
                    Faction owedTo = lender(server, loan.lender);
                    TransactionReason reason = owedTo != null ? TransactionReason.FACTION : TransactionReason.SINK;
                    ServerPlayer online = server.getPlayerList().getPlayer(id);
                    if (online != null) {
                        CurrencyApi.withdraw(online, collect, reason, "loan auto-repay");
                        net.fugginbeenus.notchcurrency.compat.Msg.chat(online, Component.literal("Loan auto-repaid ").withStyle(ChatFormatting.GRAY)
                                .append(NotchCurrency.coins(collect))
                                .append(Component.literal(" from your balance.").withStyle(ChatFormatting.GRAY)));
                    } else {
                        BalanceStore.add(server, id, -collect, reason, "loan auto-repay");
                    }
                    if (owedTo != null) NpcBank.put(server, owedTo, collect, "loan auto-repay");
                    loan.debt -= collect;
                }
            }
            if (loan.debt <= 0) {
                state.setDebt(id, 0);
                continue;
            }

            boolean overdue = now >= loan.dueTime;
            ServerPlayer online = server.getPlayerList().getPlayer(id);
            long ceiling = debtCeiling();
            if (ceiling > 0 && loan.debt > ceiling) loan.debt = ceiling;
            if (overdue) {
                if (!loan.lateFeeApplied && lateFeePercent > 0) {
                    loan.debt += loan.debt * lateFeePercent / 100;
                    loan.lateFeeApplied = true;
                    if (online != null) net.fugginbeenus.notchcurrency.compat.Msg.chat(online, Component.literal("⚠ Your loan is OVERDUE - a "
                            + lateFeePercent + "% late fee was added.").withStyle(ChatFormatting.RED));
                }
                loan.debt += loan.debt * overdueInterestPercent / 100;
            } else {
                loan.debt += loan.debt * interestPercent / 100;
            }
            boolean capped = ceiling > 0 && loan.debt >= ceiling;
            if (capped) loan.debt = ceiling;
            if (overdue && online != null) {
                net.fugginbeenus.notchcurrency.compat.Msg.chat(online, Component.literal(capped
                                ? "Overdue loan - your debt has hit the ceiling and will not grow past "
                                : "Overdue loan penalty interest applied - you owe ")
                        .withStyle(ChatFormatting.RED).append(NotchCurrency.coins(loan.debt)).append(Component.literal(".").withStyle(ChatFormatting.RED)));
            }
            state.markDirtyPublic();
        }
    }

    public static long worldTime(MinecraftServer server) {
        ServerLevel ow = server.overworld();
        return ow == null ? 0L : ow.getGameTime();
    }

    public static int daysLeft(MinecraftServer server, UUID player) {
        LoanState.Loan l = LoanState.get(server).get(player);
        if (l == null || l.debt <= 0) return 0;
        return (int) Math.ceil((l.dueTime - worldTime(server)) / (double) TICKS_PER_DAY);
    }
}
