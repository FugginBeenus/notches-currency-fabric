package net.fugginbeenus.notchcurrency.mixin;

//? if <1.21.11 {
import net.fugginbeenus.notchcurrency.client.NotchHud;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiCoinMixin {

    //? if >=1.21 {
    /*@Inject(method = "renderChat", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V"))
    private void notchcurrency$coinUnderChat(GuiGraphics ctx, net.minecraft.client.DeltaTracker tick, CallbackInfo info) {
        NotchHud.renderUnderChat(ctx);
    }
    *///?} else {
    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;render(Lnet/minecraft/client/gui/GuiGraphics;III)V"))
    private void notchcurrency$coinUnderChat(GuiGraphics ctx, float tickDelta, CallbackInfo info) {
        NotchHud.renderUnderChat(ctx);
    }
    //?}
}
//?}
