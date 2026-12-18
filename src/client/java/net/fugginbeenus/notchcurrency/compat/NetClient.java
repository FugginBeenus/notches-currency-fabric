package net.fugginbeenus.notchcurrency.compat;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.concurrent.Executor;

public final class NetClient {

    private NetClient() {}

    @FunctionalInterface
    public interface ClientReceiver {
        void receive(Executor client, FriendlyByteBuf buf);
    }

    public static void registerClientReceiver(ResourceLocation id, ClientReceiver receiver) {
        //? if >=1.21 {
        /*ClientPlayNetworking.registerGlobalReceiver(Net.channel(id), (payload, context) ->
                receiver.receive(NetClient::inOrder, Net.toBuf(payload)));
        *///?} else {
        ClientPlayNetworking.registerGlobalReceiver(id,
                (client, handler, buf, responseSender) -> receiver.receive(NetClient::inOrder, buf));
        //?}
    }

    private static void inOrder(Runnable task) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSameThread()) task.run();
        else mc.execute(task);
    }

    public static void sendToServer(ResourceLocation id, FriendlyByteBuf buf) {
        //? if >=1.21 {
        /*ClientPlayNetworking.send(new Net.RawPayload(Net.channel(id), Net.toBytes(buf)));
        *///?} else {
        ClientPlayNetworking.send(id, buf);
        //?}
    }
}
