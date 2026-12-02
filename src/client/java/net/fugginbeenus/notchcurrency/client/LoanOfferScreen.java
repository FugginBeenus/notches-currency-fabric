package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.core.CurrencyText;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class LoanOfferScreen extends Screen {

    private static final int W = 200, H = 148, PAD = 12, BTN_H = 16, BTN_Y = 120;

    private final LoanAppScreen.View view;
    private int px, py;

    public LoanOfferScreen(LoanAppScreen.View view) {
        super(Component.literal("Loan Offer"));
        this.view = view;
    }

    @Override
    protected void init() {
        px = (this.width - W) / 2;
        py = (this.height - H) / 2;
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        NotchWidgets.panel(ctx, px, py, W, H);
        NotchWidgets.title(ctx, this.font, "Loan Offer", px + W / 2, py + 8, NotchWidgets.Plate.PARCHMENT);
        int tw = W - PAD * 2;
        ctx.drawString(this.font, NotchWidgets.fit(this.font, "From " + view.lender(), tw), px + PAD, py + 20,
                NotchTheme.TEXT_DARK, false);
        ctx.drawString(this.font, NotchWidgets.fit(this.font, "You asked: " + LoanAppScreen.money(view.amount()) + " "
                + CurrencyText.word() + ", " + view.days() + " days", tw), px + PAD, py + 32, NotchTheme.TEXT_MUTED, false);
        NotchWidgets.divider(ctx, px + 8, py + 44, W - 16);
        String amount = LoanAppScreen.money(view.offerAmount());
        ctx.drawString(this.font, "They offer", px + PAD, py + 54, NotchTheme.TEXT_DARK, false);
        int cw = 18 + this.font.width(amount) - 1 + 4;
        NotchWidgets.coinField(ctx, this.font, px + W - PAD - cw, py + 49, amount, NotchWidgets.COIN_GOLD);
        ctx.drawString(this.font, "For " + view.offerDays() + " days, " + view.offerInterest() + "% per cycle", px + PAD,
                py + 68, NotchTheme.TEXT_DARK, false);
        if (!view.reply().isEmpty()) {
            List<FormattedCharSequence> lines = this.font.split(
                    Component.literal("\"" + view.reply() + "\"").withStyle(ChatFormatting.ITALIC), tw);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                ctx.drawString(this.font, lines.get(i), px + PAD, py + 80 + i * 10, NotchTheme.TEXT_MUTED, false);
            }
        }
        NotchWidgets.centerText(ctx, this.font, "The loan starts if you accept.", px + W / 2, py + 104,
                NotchTheme.TEXT_MUTED, false);
        int half = (W - PAD * 2 - 6) / 2, by = py + BTN_Y;
        NotchWidgets.primaryButton(ctx, this.font, px + PAD, by, half, BTN_H, "Accept",
                over(mouseX, mouseY, px + PAD, by, half, BTN_H));
        NotchWidgets.dangerButton(ctx, this.font, px + PAD + half + 6, by, half, BTN_H, "Decline",
                over(mouseX, mouseY, px + PAD + half + 6, by, half, BTN_H));
        //? if >=26.1 {
        /*super.extractRenderState(ctx, mouseX, mouseY, delta);
        *///?} else {
        super.render(ctx, mouseX, mouseY, delta);
        //?}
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
            int half = (W - PAD * 2 - 6) / 2, by = py + BTN_Y;
            boolean accept = over(mx, my, px + PAD, by, half, BTN_H);
            boolean decline = over(mx, my, px + PAD + half + 6, by, half, BTN_H);
            if (accept || decline) {
                NotchWidgets.click();
                NotchPacketsClient.sendLoanOfferAnswer(view.id(), accept);
                this.onClose();
                return true;
            }
        }
        //? if >=1.21.11 {
        /*return super.mouseClicked(event, doubleClick);
        *///?} else {
        return super.mouseClicked(mouseX, mouseY, button);
        //?}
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
