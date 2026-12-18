package net.fugginbeenus.notchcurrency.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class Give {

    private Give() {}

    public static void drop(Player player, ItemStack stack) {
        //? if >=26.3 {
        /*player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
        *///?} else {
        player.drop(stack, false);
        //?}
    }

    public static void placeBack(Player player, ItemStack stack) {
        //? if >=26.3 {
        /*player.getInventory().placeItemBackInInventory(stack, net.minecraft.util.Prediction.SERVER_ONLY);
        *///?} else {
        player.getInventory().placeItemBackInInventory(stack);
        //?}
    }

    public static void useUp(Player player, ItemStack stack) {
        stack.shrink(1);
        var inv = player.getInventory();
        for (int i = 0; stack.isEmpty() && i < inv.getContainerSize(); i++) {
            if (inv.getItem(i) == stack) inv.setItem(i, ItemStack.EMPTY);
        }
    }
}
