package net.fugginbeenus.notchcurrency.economy.npc;

import net.fugginbeenus.notchcurrency.compat.Colors;
import net.fugginbeenus.notchcurrency.compat.Msg;
import net.fugginbeenus.notchcurrency.compat.Net;
import net.fugginbeenus.notchcurrency.compat.Screens;
import net.fugginbeenus.notchcurrency.economy.FactionBank;
import net.fugginbeenus.notchcurrency.economy.NpcBank;
import net.fugginbeenus.notchcurrency.economy.loan.LoanManager;
import net.fugginbeenus.notchcurrency.entity.NotchNpcEntity;
import net.fugginbeenus.notchcurrency.net.NotchPackets;
import net.fugginbeenus.notchcurrency.npc.faction.Faction;
import net.fugginbeenus.notchcurrency.npc.faction.FactionState;
import net.fugginbeenus.notchcurrency.ui.ATMTestScreenHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BankerTabs {

    public static final int ACCOUNT = 0, LOANS = 1, FACTION = 2;
    private static final double REACH = 16.0;
    private static final Map<UUID, UUID> SESSION = new HashMap<>();

    private BankerTabs() {}

    public static void open(ServerPlayer sp, @Nullable Entity npc, int tab) {
        if (!(npc instanceof NotchNpcEntity banker)) {
            openAtm(sp);
            return;
        }
        SESSION.put(sp.getUUID(), banker.getUUID());
        show(sp, banker, tab);
    }

    public static void switchTo(ServerPlayer sp, int tab) {
        NotchNpcEntity banker = banker(sp);
        if (banker == null) {
            sp.closeContainer();
            return;
        }
        show(sp, banker, tab);
    }

    public static void factionAction(ServerPlayer sp, int action, long amount) {
        NotchNpcEntity banker = banker(sp);
        Faction faction = playerFaction(sp);
        if (banker == null || faction == null) return;
        if (action == 0) FactionBank.deposit(sp, faction, amount);
        else FactionBank.withdraw(sp, faction, amount);
        show(sp, banker, FACTION);
    }

    public static void openAtm(ServerPlayer sp) {
        sp.openMenu(new SimpleMenuProvider(
                (containerId, inv, p) -> new ATMTestScreenHandler(containerId, inv),
                Component.translatable("screen.notchcurrency.atm")));
    }

    @Nullable
    public static NotchNpcEntity banker(ServerPlayer sp) {
        UUID id = SESSION.get(sp.getUUID());
        Entity e = id == null ? null : sp.serverLevel().getEntity(id);
        if (!(e instanceof NotchNpcEntity banker) || banker.getRole() != NpcRole.BANKER) return null;
        return banker.distanceToSqr(sp) <= REACH * REACH ? banker : null;
    }

    @Nullable
    public static Faction playerFaction(ServerPlayer sp) {
        MinecraftServer server = sp.level().getServer();
        if (server == null || !FactionBank.enabled()) return null;
        FactionState state = FactionState.get(server);
        String id = state.factionIdOf(sp.getUUID());
        return id == null || id.isEmpty() ? null : state.get(Faction.rootId(id));
    }

    private static int tabs(ServerPlayer sp) {
        int mask = 1 << ACCOUNT;
        if (LoanManager.isEnabled()) mask |= 1 << LOANS;
        if (playerFaction(sp) != null) mask |= 1 << FACTION;
        return mask;
    }

    private static void show(ServerPlayer sp, NotchNpcEntity banker, int tab) {
        int mask = tabs(sp);
        if ((mask & (1 << tab)) == 0) tab = ACCOUNT;
        Faction lender = NpcBank.of(banker);
        Screens.closeQuietly(sp);
        FriendlyByteBuf buf = Net.buf();
        buf.writeVarInt(mask);
        buf.writeVarInt(tab);
        buf.writeUtf(lender == null ? "" : NpcBank.name(lender));
        Net.sendToClient(sp, NotchPackets.BANK_TABS, buf);
        switch (tab) {
            case LOANS -> LoanManager.openScreen(sp, lender, net.fugginbeenus.notchcurrency.economy.loan.LoanTerms.of(banker));
            case FACTION -> sendFactionBank(sp);
            default -> openAtm(sp);
        }
    }

    private static void sendFactionBank(ServerPlayer sp) {
        Faction faction = playerFaction(sp);
        MinecraftServer server = sp.level().getServer();
        if (faction == null || server == null) {
            Msg.chat(sp, Component.literal("You are not in a faction.").withStyle(ChatFormatting.GRAY));
            return;
        }
        FriendlyByteBuf buf = Net.buf();
        buf.writeUtf(faction.displayName());
        buf.writeUtf(Colors.name(faction.color()));
        buf.writeVarLong(FactionBank.balance(server, faction));
        buf.writeBoolean(FactionBank.isMember(sp, faction));
        buf.writeBoolean(FactionBank.canWithdraw(sp, faction));
        buf.writeVarInt(LoanManager.requestsOn() && FactionBank.canWithdraw(sp, faction)
                ? net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.waitingCount(sp) : -1);
        Net.sendToClient(sp, NotchPackets.FACTION_BANK_OPEN, buf);
    }
}
