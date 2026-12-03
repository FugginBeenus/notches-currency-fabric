package net.fugginbeenus.notchcurrency.item;

import net.fugginbeenus.notchcurrency.compat.StackData;
import net.fugginbeenus.notchcurrency.core.CurrencyText;
import net.fugginbeenus.notchcurrency.economy.loan.LoanApplications;
import net.fugginbeenus.notchcurrency.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LoanLetterItem extends Item {

    public static final String APPLICATION = "application", APPROVED = "approved", DECLINED = "declined",
            EXPIRED = "expired", LAPSED = "lapsed", OFFER = "offer", CLOSED = "closed";
    private static final String K_KIND = "LetterKind", K_APP = "LetterApp", K_TO = "LetterTo",
            K_TITLE = "LetterTitle", K_COINS = "LetterCoins", K_LINES = "LetterLines";

    public LoanLetterItem(Properties settings) {
        super(settings.stacksTo(1));
    }

    public static ItemStack create(String kind, UUID app, UUID to, String title, List<String> lines, long coins) {
        ItemStack stack = new ItemStack(ModItems.LETTER);
        StackData.putString(stack, K_KIND, kind);
        StackData.putString(stack, K_APP, app.toString());
        StackData.putString(stack, K_TO, to.toString());
        StackData.putString(stack, K_TITLE, title);
        if (coins > 0) StackData.putLong(stack, K_COINS, coins);
        StackData.putInt(stack, K_LINES, lines.size());
        for (int i = 0; i < lines.size(); i++) StackData.putString(stack, K_LINES + i, lines.get(i));
        return stack;
    }

    public static String kind(ItemStack stack) {
        return text(stack, K_KIND);
    }

    @Nullable
    public static UUID app(ItemStack stack) {
        return uuid(text(stack, K_APP));
    }

    public static String title(ItemStack stack) {
        return text(stack, K_TITLE);
    }

    public static long coins(ItemStack stack) {
        return StackData.has(stack, K_COINS) ? StackData.getLong(stack, K_COINS) : 0L;
    }

    public static List<String> lines(ItemStack stack) {
        List<String> out = new ArrayList<>();
        int n = StackData.has(stack, K_LINES) ? StackData.getInt(stack, K_LINES) : 0;
        for (int i = 0; i < n; i++) out.add(text(stack, K_LINES + i));
        return out;
    }

    private static String text(ItemStack stack, String key) {
        return StackData.has(stack, key) ? StackData.getString(stack, key) : "";
    }

    private static List<String> wrap(String line, int max) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : line.split(" ")) {
            if (cur.length() > 0 && cur.length() + 1 + word.length() > max) {
                out.add(cur.toString());
                cur.setLength(0);
            }
            if (cur.length() > 0) cur.append(' ');
            cur.append(word);
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    @Nullable
    private static UUID uuid(String s) {
        try {
            return s.isEmpty() ? null : UUID.fromString(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    //? if >=1.21.11 {
    /*@Override
    public net.minecraft.world.InteractionResult use(Level world, Player user, InteractionHand hand) {
    *///?} else {
    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level world, Player user,
                                                                      InteractionHand hand) {
    //?}
        ItemStack held = user.getItemInHand(hand);
        if (!world.isClientSide && user instanceof ServerPlayer sp && !kind(held).isEmpty()) {
            LoanApplications.useLetter(sp, held);
        }
        //? if >=1.21.11 {
        /*return net.minecraft.world.InteractionResult.SUCCESS;
        *///?} else {
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(held, world.isClientSide);
        //?}
    }

    @Override
    public Component getName(ItemStack stack) {
        String title = title(stack);
        if (title.isEmpty()) return super.getName(stack);
        return Component.literal(title).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    //? if >=1.21.11 {
    /*public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context,
                                net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> lines,
                                net.minecraft.world.item.TooltipFlag type) {
        List<Component> tooltip = new java.util.ArrayList<>();
    *///?} elif >=1.21 {
    /*public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, net.minecraft.world.item.TooltipFlag type) {
    *///?} else {
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip,
                                TooltipFlag context) {
    //?}
        for (String line : lines(stack)) {
            for (String part : wrap(line, 40)) tooltip.add(Component.literal(part).withStyle(ChatFormatting.GRAY));
        }
        long coins = coins(stack);
        if (coins > 0) {
            tooltip.add(Component.literal("Inside: " + coins + " " + CurrencyText.word()).withStyle(ChatFormatting.GOLD));
        }
        String kind = kind(stack);
        if (!kind.isEmpty()) {
            tooltip.add(Component.literal(APPROVED.equals(kind) ? "Right-click to collect."
                    : APPLICATION.equals(kind) || OFFER.equals(kind) ? "Right-click to answer." : "Right-click to read.")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        //? if >=1.21.11 {
        /*tooltip.forEach(lines);
        super.appendHoverText(stack, context, display, lines, type);
        *///?} elif >=1.21 {
        /*super.appendHoverText(stack, context, tooltip, type);
        *///?} else {
        super.appendHoverText(stack, world, tooltip, context);
        //?}
    }
}
