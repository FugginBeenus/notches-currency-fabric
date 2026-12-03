package net.fugginbeenus.notchcurrency.client.npc;

import net.fugginbeenus.notchcurrency.npc.dialogue.DialogueAction;
import net.minecraft.client.Minecraft;

public final class NpcActionEditing {

    private NpcActionEditing() {}

    public static net.minecraft.world.item.ItemStack heldItem() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? net.minecraft.world.item.ItemStack.EMPTY : mc.player.getMainHandItem();
    }

    public static boolean useHeld(net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition c) {
        net.minecraft.world.item.ItemStack held = heldItem();
        if (!net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.fitsAsItem(held)) return false;
        c.setItem(held);
        c.setValue(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(held.getItem()).toString());
        return true;
    }

    public static java.util.List<net.minecraft.network.chat.Component> heldTip(boolean exact) {
        java.util.List<net.minecraft.network.chat.Component> out = new java.util.ArrayList<>();
        if (exact) {
            out.add(net.minecraft.network.chat.Component.literal("Clear").withStyle(net.minecraft.ChatFormatting.WHITE));
            out.add(net.minecraft.network.chat.Component.literal("Any item with this id counts again.")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
            return out;
        }
        out.add(net.minecraft.network.chat.Component.literal("Use held item").withStyle(net.minecraft.ChatFormatting.WHITE));
        net.minecraft.world.item.ItemStack held = heldItem();
        if (held.isEmpty()) {
            out.add(net.minecraft.network.chat.Component.literal("Your hand is empty.").withStyle(net.minecraft.ChatFormatting.RED));
            out.add(net.minecraft.network.chat.Component.literal("Hold the item, then open this again.")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        } else if (!net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.fitsAsItem(held)) {
            out.add(net.minecraft.network.chat.Component.literal("That item has too much data to save.")
                    .withStyle(net.minecraft.ChatFormatting.RED));
        } else {
            out.add(net.minecraft.network.chat.Component.literal("Saves the item in your hand:")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
            out.add(held.getHoverName());
            out.add(net.minecraft.network.chat.Component.literal("Only that exact item counts.")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        return out;
    }

    public static void drawExact(net.minecraft.client.gui.GuiGraphics ctx, net.minecraft.client.gui.Font font,
                                 net.minecraft.world.item.ItemStack stack, int x, int y, int w) {
        ctx.renderItem(stack, x + 1, y - 1);
        net.fugginbeenus.notchcurrency.client.ui.NotchWidgets.styledLine(ctx, font, stack.getHoverName(),
                x + 19, y + 3, w - 22, 0xFFE0E0E0, false);
    }

    public static final DialogueAction.Type[] PALETTE = {
            DialogueAction.Type.SAY_LINE,
            DialogueAction.Type.PAY_COINS,
            DialogueAction.Type.CHARGE_COINS,
            DialogueAction.Type.GIVE_ITEM,
            DialogueAction.Type.HEAL_PLAYER,
            DialogueAction.Type.GIVE_EFFECT,
            DialogueAction.Type.TELEPORT,
            DialogueAction.Type.GIVE_QUEST,
            DialogueAction.Type.TURN_IN_QUEST,
            DialogueAction.Type.PLAY_ANIMATION,
            DialogueAction.Type.PLAY_PARTICLES,
            DialogueAction.Type.RUN_COMMAND,
            DialogueAction.Type.RUN_COMMAND_AS_PLAYER,
    };

    public static boolean adminActionsAllowed() {
        return net.fugginbeenus.notchcurrency.compat.PermsClient.can(net.fugginbeenus.notchcurrency.net.AdminFlags.NPC_COMMANDS);
    }

    public static boolean needsValue(DialogueAction.Type t) {
        return t == DialogueAction.Type.SAY_LINE || t == DialogueAction.Type.GIVE_ITEM
                || t == DialogueAction.Type.GIVE_EFFECT || t == DialogueAction.Type.TELEPORT
                || t == DialogueAction.Type.GIVE_QUEST || t == DialogueAction.Type.TURN_IN_QUEST
                || t == DialogueAction.Type.PLAY_ANIMATION
                || t == DialogueAction.Type.PLAY_PARTICLES
                || t == DialogueAction.Type.RUN_COMMAND || t == DialogueAction.Type.RUN_COMMAND_AS_PLAYER;
    }

    public static boolean needsAmount(DialogueAction.Type t) {
        return t == DialogueAction.Type.PAY_COINS || t == DialogueAction.Type.CHARGE_COINS
                || t == DialogueAction.Type.GIVE_ITEM || t == DialogueAction.Type.HEAL_PLAYER
                || t == DialogueAction.Type.GIVE_EFFECT;
    }

    public static boolean condNeedsValue(net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type t) {
        return t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.HAS_ITEM
                || t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.IS_FACTION
                || condIsQuest(t);
    }

    public static boolean condNeedsAmount(net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type t) {
        return t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.HAS_COINS
                || t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.HAS_ITEM
                || t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.HAS_XP_LEVEL;
    }

    public static boolean condIsQuest(net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type t) {
        return t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.QUEST_TAKEN
                || t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.QUEST_DONE
                || t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.QUEST_NOT_DONE
                || t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.QUEST_READY
                || t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueCondition.Type.QUEST_NOT_STARTED;
    }

    public static String actionName(DialogueAction.Type t) {
        return switch (t) {
            case SAY_LINE -> "Say a line";
            case PAY_COINS -> "Pay player coins";
            case CHARGE_COINS -> "Charge coins";
            case GIVE_ITEM -> "Give item";
            case RUN_COMMAND -> "Server command";
            case RUN_COMMAND_AS_PLAYER -> "Player command";
            case HEAL_PLAYER -> "Heal player";
            case GIVE_EFFECT -> "Give effect";
            case TELEPORT -> "Teleport player";
            case GIVE_QUEST -> "Give quest";
            case TURN_IN_QUEST -> "Turn in quest";
            case PLAY_ANIMATION -> "Play animation";
            case PLAY_PARTICLES -> "Play particles";
            default -> "None";
        };
    }

    public static String valueHint(DialogueAction.Type t) {
        return switch (t) {
            case SAY_LINE -> "what it says";
            case GIVE_ITEM -> "item id, e.g. minecraft:bread";
            case RUN_COMMAND, RUN_COMMAND_AS_PLAYER -> "command, without the slash";
            case GIVE_EFFECT -> "effect id, e.g. minecraft:regeneration";
            case TELEPORT -> "x y z, or world x y z";
            case GIVE_QUEST, TURN_IN_QUEST -> "quest name";
            case PLAY_ANIMATION -> "animation name";
            case PLAY_PARTICLES -> "effect name";
            default -> "";
        };
    }

    public static void cycleType(DialogueAction a) {
        int at = 0;
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i] == a.type()) {
                at = i;
                break;
            }
        }
        for (int step = 1; step <= PALETTE.length; step++) {
            DialogueAction.Type next = PALETTE[(at + step) % PALETTE.length];
            if (DialogueAction.isAdminOnly(next) && !adminActionsAllowed()) continue;
            a.setType(next);
            return;
        }
    }

    public static String describe(DialogueAction a) {
        String name = actionName(a.type());
        if (a.type() == DialogueAction.Type.HEAL_PLAYER) return name + ": " + a.amount() + " hearts";
        if (a.type() == DialogueAction.Type.GIVE_EFFECT) {
            return name + ": " + shorten(a.value()) + " " + a.amount() + "s";
        }
        if (needsAmount(a.type()) && needsValue(a.type())) {
            return name + ": " + a.amount() + "x " + shorten(a.value());
        }
        if (needsAmount(a.type())) return name + ": " + a.amount();
        if (needsValue(a.type())) return name + ": " + shorten(a.value());
        return name;
    }

    private static String shorten(String s) {
        if (s == null || s.isBlank()) return "(empty)";
        return s.length() <= 22 ? s : s.substring(0, 21) + "...";
    }
}
