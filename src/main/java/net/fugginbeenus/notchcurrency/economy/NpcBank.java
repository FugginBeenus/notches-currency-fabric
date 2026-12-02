package net.fugginbeenus.notchcurrency.economy;

import net.fugginbeenus.notchcurrency.entity.NotchNpcEntity;
import net.fugginbeenus.notchcurrency.npc.faction.Faction;
import net.fugginbeenus.notchcurrency.npc.faction.FactionState;
import net.fugginbeenus.notchcurrency.shop.PlayerShop;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class NpcBank {

    private NpcBank() {}

    @Nullable
    public static Faction of(@Nullable Entity entity) {
        if (!(entity instanceof NotchNpcEntity npc) || !npc.usesFactionBank() || !FactionBank.enabled()) return null;
        MinecraftServer server = npc.level().getServer();
        if (server == null || npc.getFactionId().isEmpty()) return null;
        return FactionState.get(server).get(npc.getFactionId());
    }

    @Nullable
    public static Faction ofShop(MinecraftServer server, PlayerShop shop) {
        UUID id = shop.getLinkedNpcId();
        if (id == null) return null;
        for (ServerLevel level : server.getAllLevels()) {
            Entity e = level.getEntity(id);
            if (e != null) return of(e);
        }
        return null;
    }

    public static boolean take(MinecraftServer server, Faction bank, long amount, String detail) {
        return amount <= 0 || FactionBank.hold(server, bank, amount, detail);
    }

    public static void put(MinecraftServer server, Faction bank, long amount, String detail) {
        if (amount > 0) FactionBank.giveBack(server, bank.id(), amount, detail);
    }

    public static String name(Faction bank) {
        return "the " + bank.displayName() + (bank.isHouse() ? " House" : "") + " bank";
    }

    public static void keepIfAllowed(ServerPlayer keeper, NotchNpcEntity npc) {
        if (!npc.usesFactionBank()) return;
        MinecraftServer server = keeper.level().getServer();
        Faction f = server == null || npc.getFactionId().isEmpty() ? null : FactionState.get(server).get(npc.getFactionId());
        if (f == null || !FactionBank.canWithdraw(keeper, f)) npc.setUsesFactionBank(false);
    }

    public static void keepIfFounder(MinecraftServer server, UUID keeper, NotchNpcEntity npc) {
        if (!npc.usesFactionBank()) return;
        Faction f = npc.getFactionId().isEmpty() ? null : FactionState.get(server).get(npc.getFactionId());
        if (f == null || !keeper.equals(f.founder())) npc.setUsesFactionBank(false);
    }
}
