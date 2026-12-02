package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.core.CurrencyText;
import net.fugginbeenus.notchcurrency.economy.npc.BankerTabs;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LoanApplyScreen extends Screen {

    private static final int W = 176, H = 176, PAD = 12, BTN_Y = 148, BTN_H = 16;

    private final long limit;
    private final int days;
    private final int interest;
    private final String lender;
    private final boolean fromBanker;
    private int px, py;
    private EditBox amountField, daysField, noteField;

    public LoanApplyScreen(long limit, int days, int interest, String lender, boolean fromBanker) {
        super(Component.literal("Ask for a loan"));
        this.limit = limit;
        this.days = days;
        this.interest = interest;
        this.lender = lender;
        this.fromBanker = fromBanker;
    }

    @Override
    protected void init() {
        px = (this.width - W) / 2;
        py = (this.height - H) / 2;
        amountField = field(px + 74, py + 70, W - 74 - PAD - 4, 10, "coins");
        net.fugginbeenus.notchcurrency.compat.Render.setFilter(amountField, s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        daysField = field(px + 74, py + 90, W - 74 - PAD - 4, 3, "days");
        net.fugginbeenus.notchcurrency.compat.Render.setFilter(daysField, s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        noteField = field(px + PAD + 4, py + 124, W - PAD * 2 - 8, 64, "a short note (optional)");
        setInitialFocus(amountField);
    }

    private EditBox field(int x, int y, int w, int max, String hint) {
        EditBox box = new EditBox(this.font, x, y, w, 10, Component.literal(hint));
        box.setMaxLength(max);
        box.setBordered(false);
        box.setHint(Component.literal(hint).withStyle(ChatFormatting.DARK_GRAY));
        addRenderableWidget(box);
        return box;
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        NotchWidgets.panel(ctx, px, py, W, H);
        NotchWidgets.title(ctx, this.font, "Ask for a Loan", px + W / 2, py + 8, NotchWidgets.Plate.BRASS);
        int tw = W - PAD * 2;
        NotchWidgets.centerText(ctx, this.font, NotchWidgets.fit(this.font, "From " + lender, tw), px + W / 2, py + 20,
                NotchTheme.TEXT_DARK, false);
        NotchWidgets.centerText(ctx, this.font, NotchWidgets.fit(this.font, "Instant limit: " + compact(limit), tw),
                px + W / 2, py + 34, NotchTheme.TEXT_MUTED, false);
        NotchWidgets.centerText(ctx, this.font, NotchWidgets.fit(this.font, "for " + days + " days, " + interest + "% per cycle", tw),
                px + W / 2, py + 44, NotchTheme.TEXT_MUTED, false);
        NotchWidgets.divider(ctx, px + 8, py + 56, W - 16);
        ctx.drawString(this.font, "Amount", px + PAD, py + 70, NotchTheme.TEXT_DARK, false);
        NotchWidgets.inset(ctx, px + 70, py + 66, W - 70 - PAD, 15, NotchTheme.DEEP);
        ctx.drawString(this.font, "Days", px + PAD, py + 90, NotchTheme.TEXT_DARK, false);
        NotchWidgets.inset(ctx, px + 70, py + 86, W - 70 - PAD, 15, NotchTheme.DEEP);
        ctx.drawString(this.font, "Note", px + PAD, py + 108, NotchTheme.TEXT_DARK, false);
        NotchWidgets.inset(ctx, px + PAD, py + 120, W - PAD * 2, 15, NotchTheme.DEEP);
        int half = (W - PAD * 2 - 6) / 2;
        NotchWidgets.primaryButton(ctx, this.font, px + PAD, py + BTN_Y, half, BTN_H, "Send",
                over(mouseX, mouseY, px + PAD, py + BTN_Y, half, BTN_H));
        NotchWidgets.neutralButton(ctx, this.font, px + PAD + half + 6, py + BTN_Y, half, BTN_H, "Back",
                over(mouseX, mouseY, px + PAD + half + 6, py + BTN_Y, half, BTN_H));
        //? if >=26.1 {
        /*super.extractRenderState(ctx, mouseX, mouseY, delta);
        *///?} else {
        super.render(ctx, mouseX, mouseY, delta);
        //?}
    }

    private String compact(long amount) {
        return String.format(java.util.Locale.ROOT, "%,d", amount) + " " + CurrencyText.word();
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
    *///?} else {
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
    //?}
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            int mx = (int) mouseX, my = (int) mouseY;
            int half = (W - PAD * 2 - 6) / 2;
            if (over(mx, my, px + PAD, py + BTN_Y, half, BTN_H)) {
                long amount = number(amountField.getValue());
                long d = number(daysField.getValue());
                if (amount > 0 && d > 0) {
                    NotchWidgets.click();
                    NotchPacketsClient.sendLoanApply(amount, (int) Math.min(d, 365), noteField.getValue().trim(), fromBanker);
                }
                return true;
            }
            if (over(mx, my, px + PAD + half + 6, py + BTN_Y, half, BTN_H)) {
                NotchWidgets.click();
                back();
                return true;
            }
        }
        //? if >=1.21.11 {
        /*return super.mouseClicked(event, doubleClick);
        *///?} else {
        return super.mouseClicked(mouseX, mouseY, button);
        //?}
    }

    private void back() {
        if (fromBanker) {
            NotchPacketsClient.sendBankTab(BankerTabs.LOANS);
        } else if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.connection.sendCommand("loan");
        }
    }

    private static long number(String s) {
        try {
            return s.isEmpty() ? 0 : Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static boolean over(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    //? if >=1.21.11 {
    /*@Override
    protected void renderBlurredBackground(net.minecraft.client.gui.GuiGraphics ctx) {
    }
    *///?} elif >=1.21 {
    /*@Override
    protected void renderBlurredBackground(float delta) {
    }
    *///?}

    //? if >=1.21 {
    /*@Override
    public void renderBackground(net.minecraft.client.gui.GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    }
    *///?}
}
