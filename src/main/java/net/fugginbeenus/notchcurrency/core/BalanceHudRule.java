package net.fugginbeenus.notchcurrency.core;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fugginbeenus.notchcurrency.compat.Net;
import net.fugginbeenus.notchcurrency.config.NotchConfig;
import net.fugginbeenus.notchcurrency.config.NotchConfigIO;
import net.fugginbeenus.notchcurrency.net.NotchPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class BalanceHudRule {

    private static volatile MinecraftServer server;

    private BalanceHudRule() {}

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(s -> server = s);
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> server = null);
    }

    public static void applyConfig(NotchConfig cfg) {
        MinecraftServer s = server;
        if (s != null) s.execute(() -> {
            for (ServerPlayer sp : s.getPlayerList().getPlayers()) sendTo(sp);
        });
    }

    public static void sendTo(ServerPlayer sp) {
        MinecraftServer s = sp.level().getServer();
        if (s != null && net.fugginbeenus.notchcurrency.compat.Profiles.isSingleplayerOwner(s, sp)) return;
        FriendlyByteBuf buf = Net.buf();
        buf.writeBoolean(NotchConfigIO.get().hud.balanceAllowed);
        Net.sendToClient(sp, NotchPackets.BALANCE_HUD, buf);
    }
}
