package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.core.CurrencyText;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.UUID;

public class LoanAppScreen extends Screen {

    public record View(UUID id, String applicant, long amount, int days, int interest, String note,
                       String lender, String status, boolean canDecide) {}

    private static final int W = 200, PAD = 12, BTN_H = 16;

    private final View view;
    private final int h;
    private int px, py;
    private EditBox messageField;

    public LoanAppScreen(View view) {
        super(Component.literal("Loan Application"));
        this.view = view;
        this.h = view.canDecide() ? 182 : 132;
    }

    @Override
    protected void init() {
        px = (this.width - W) / 2;
        py = (this.height - h) / 2;
        if (view.canDecide()) {
            messageField = new EditBox(this.font, px + PAD + 4, py + 134, W - PAD * 2 - 8, 10, Component.literal("Message"));
            messageField.setMaxLength(120);
            messageField.setBordered(false);
            messageField.setHint(Component.literal("a message (optional)").withStyle(ChatFormatting.DARK_GRAY));
            addRenderableWidget(messageField);
            setInitialFocus(messageField);
        }
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        NotchWidgets.panel(ctx, px, py, W, h);
        NotchWidgets.title(ctx, this.font, "Loan Application", px + W / 2, py + 8, NotchWidgets.Plate.PARCHMENT);
        ctx.drawString(this.font, NotchWidgets.fit(this.font, "From " + view.applicant(), W - PAD * 2), px + PAD, py + 20,
                NotchTheme.TEXT_DARK, false);
        ctx.drawString(this.font, NotchWidgets.fit(this.font, "To " + view.lender(), W - PAD * 2), px + PAD, py + 32,
                NotchTheme.TEXT_MUTED, false);
        NotchWidgets.divider(ctx, px + 8, py + 44, W - 16);
        String amount = String.format(java.util.Locale.ROOT, "%,d", view.amount());
        ctx.drawString(this.font, "Asks for", px + PAD, py + 54, NotchTheme.TEXT_DARK, false);
        int cw = 18 + this.font.width(amount) - 1 + 4;
        NotchWidgets.coinField(ctx, this.font, px + W - PAD - cw, py + 49, amount, NotchWidgets.COIN_GOLD);
        ctx.drawString(this.font, "For " + view.days() + " days, " + view.interest() + "% per cycle", px + PAD, py + 70,
                NotchTheme.TEXT_DARK, false);
        if (!view.note().isEmpty()) {
            List<FormattedCharSequence> lines = this.font.split(
                    Component.literal("\"" + view.note() + "\"").withStyle(ChatFormatting.ITALIC), W - PAD * 2);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                ctx.drawString(this.font, lines.get(i), px + PAD, py + 84 + i * 10, NotchTheme.TEXT_MUTED, false);
            }
        }
        if (view.canDecide()) {
            ctx.drawString(this.font, "Message", px + PAD, py + 118, NotchTheme.TEXT_DARK, false);
            NotchWidgets.inset(ctx, px + PAD, py + 130, W - PAD * 2, 15, NotchTheme.DEEP);
            int half = (W - PAD * 2 - 6) / 2, by = py + 154;
            NotchWidgets.primaryButton(ctx, this.font, px + PAD, by, half, BTN_H, "Approve",
                    over(mouseX, mouseY, px + PAD, by, half, BTN_H));
            NotchWidgets.dangerButton(ctx, this.font, px + PAD + half + 6, by, half, BTN_H, "Decline",
                    over(mouseX, mouseY, px + PAD + half + 6, by, half, BTN_H));
        } else {
            NotchWidgets.centerText(ctx, this.font, NotchWidgets.fit(this.font, statusText(), W - PAD * 2), px + W / 2, py + 112,
                    NotchTheme.TEXT_MUTED, false);
        }
        //? if >=26.1 {
        /*super.extractRenderState(ctx, mouseX, mouseY, delta);
        *///?} else {
        super.render(ctx, mouseX, mouseY, delta);
        //?}
    }

    private String statusText() {
        return switch (view.status()) {
            case "pending" -> "Waiting for an answer.";
            case "approved" -> "Approved. Waiting to be collected.";
            case "collected" -> "Approved and collected.";
            case "declined" -> "Declined.";
            case "expired" -> "Ended with no answer.";
            case "lapsed" -> "Approved, but never collected.";
            case "withdrawn" -> "Taken back by " + view.applicant() + ".";
            default -> "Already answered.";
        };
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
        if (button == InputConstants.MOUSE_BUTTON_LEFT && view.canDecide()) {
            int mx = (int) mouseX, my = (int) mouseY;
            int half = (W - PAD * 2 - 6) / 2, by = py + 154;
            boolean approve = over(mx, my, px + PAD, by, half, BTN_H);
            boolean decline = over(mx, my, px + PAD + half + 6, by, half, BTN_H);
            if (approve || decline) {
                NotchWidgets.click();
                NotchPacketsClient.sendLoanDecide(view.id(), approve, messageField.getValue().trim());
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
