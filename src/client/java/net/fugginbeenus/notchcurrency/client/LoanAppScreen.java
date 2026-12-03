package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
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
                       String lender, String status, boolean canDecide, long offerAmount, int offerDays,
                       int offerInterest, String reply, boolean canAnswer) {}

    private static final int W = 200, PAD = 12, BTN_H = 16, FIELD_X = 70, SMALL_W = 34, BTN_Y = 182;

    private final View view;
    private final int h;
    private int px, py;
    private EditBox amountField, daysField, rateField, messageField;

    public LoanAppScreen(View view) {
        super(Component.literal("Loan Application"));
        this.view = view;
        this.h = view.canDecide() ? 208 : 132;
    }

    @Override
    protected void init() {
        px = (this.width - W) / 2;
        py = (this.height - h) / 2;
        if (view.canDecide()) {
            amountField = number(px + FIELD_X + 4, py + 123, W - FIELD_X - PAD - 8, 10, view.amount());
            daysField = number(px + FIELD_X + 4, py + 143, SMALL_W - 8, 3, view.days());
            rateField = number(px + W - PAD - SMALL_W + 4, py + 143, SMALL_W - 8, 3, view.interest());
            messageField = new EditBox(this.font, px + PAD + 4, py + 164, W - PAD * 2 - 8, 10, Component.literal("Message"));
            messageField.setMaxLength(120);
            messageField.setBordered(false);
            messageField.setHint(Component.literal("a message (optional)").withStyle(ChatFormatting.DARK_GRAY));
            addRenderableWidget(messageField);
            setInitialFocus(messageField);
        }
    }

    private EditBox number(int x, int y, int w, int max, long value) {
        EditBox box = new EditBox(this.font, x, y, w, 10, Component.empty());
        box.setMaxLength(max);
        box.setBordered(false);
        net.fugginbeenus.notchcurrency.compat.Render.setFilter(box, s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        box.setValue(String.valueOf(value));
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
        NotchWidgets.panel(ctx, px, py, W, h);
        NotchWidgets.title(ctx, this.font, "Loan Application", px + W / 2, py + 8, NotchWidgets.Plate.PARCHMENT);
        ctx.drawString(this.font, NotchWidgets.fit(this.font, "From " + view.applicant(), W - PAD * 2), px + PAD, py + 20,
                NotchTheme.TEXT_DARK, false);
        ctx.drawString(this.font, NotchWidgets.fit(this.font, "To " + view.lender(), W - PAD * 2), px + PAD, py + 32,
                NotchTheme.TEXT_MUTED, false);
        NotchWidgets.divider(ctx, px + 8, py + 44, W - 16);
        String amount = money(view.amount());
        ctx.drawString(this.font, "Asks for", px + PAD, py + 54, NotchTheme.TEXT_DARK, false);
        int cw = 18 + this.font.width(amount) - 1 + 4;
        NotchWidgets.coinField(ctx, this.font, px + W - PAD - cw, py + 49, amount, NotchWidgets.COIN_GOLD);
        ctx.drawString(this.font, "For " + view.days() + " days, " + view.interest() + "% per cycle", px + PAD, py + 68,
                NotchTheme.TEXT_DARK, false);
        if (!view.note().isEmpty()) {
            List<FormattedCharSequence> lines = this.font.split(
                    Component.literal("\"" + view.note() + "\"").withStyle(ChatFormatting.ITALIC), W - PAD * 2);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                ctx.drawString(this.font, lines.get(i), px + PAD, py + 80 + i * 10, NotchTheme.TEXT_MUTED, false);
            }
        }
        if (view.canDecide()) {
            NotchWidgets.divider(ctx, px + 8, py + 102, W - 16);
            NotchWidgets.centerText(ctx, this.font, "Edit a number to send an offer.", px + W / 2, py + 107,
                    NotchTheme.TEXT_MUTED, false);
            ctx.drawString(this.font, "Amount", px + PAD, py + 123, NotchTheme.TEXT_DARK, false);
            NotchWidgets.inset(ctx, px + FIELD_X, py + 119, W - FIELD_X - PAD, 15, NotchTheme.DEEP);
            ctx.drawString(this.font, "Days", px + PAD, py + 143, NotchTheme.TEXT_DARK, false);
            NotchWidgets.inset(ctx, px + FIELD_X, py + 139, SMALL_W, 15, NotchTheme.DEEP);
            String rate = "Rate %";
            ctx.drawString(this.font, rate, px + W - PAD - SMALL_W - 6 - this.font.width(rate), py + 143,
                    NotchTheme.TEXT_DARK, false);
            NotchWidgets.inset(ctx, px + W - PAD - SMALL_W, py + 139, SMALL_W, 15, NotchTheme.DEEP);
            NotchWidgets.inset(ctx, px + PAD, py + 160, W - PAD * 2, 15, NotchTheme.DEEP);
            int half = (W - PAD * 2 - 6) / 2, by = py + BTN_Y;
            String label = changed() ? "Send offer" : "Approve";
            if (valid()) {
                NotchWidgets.primaryButton(ctx, this.font, px + PAD, by, half, BTN_H, label,
                        over(mouseX, mouseY, px + PAD, by, half, BTN_H));
            } else {
                NotchWidgets.disabledButton(ctx, px + PAD, by, half, BTN_H);
                NotchWidgets.centerText(ctx, this.font, label, px + PAD + half / 2, by + 4, 0xFF6E6E6E, false);
            }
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
        boolean offer = view.offerAmount() > 0;
        return switch (view.status()) {
            case "pending" -> "Waiting for an answer.";
            case "approved" -> "Approved. Waiting to be collected.";
            case "offered" -> "Offer sent: " + money(view.offerAmount()) + " for " + view.offerDays() + " days.";
            case "collected" -> offer ? "The offer was taken." : "Approved and collected.";
            case "refused" -> "The offer was turned down.";
            case "declined" -> "Declined.";
            case "expired" -> "Ended with no answer.";
            case "lapsed" -> offer ? "The offer was never answered." : "Approved, but never collected.";
            case "withdrawn" -> "Taken back by " + view.applicant() + ".";
            case "closed" -> "Ended because the bank closed.";
            default -> "Already answered.";
        };
    }

    static String money(long amount) {
        return String.format(java.util.Locale.ROOT, "%,d", amount);
    }

    private static long read(EditBox box) {
        try {
            return box.getValue().isEmpty() ? -1 : Long.parseLong(box.getValue());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean changed() {
        return read(amountField) != view.amount() || read(daysField) != view.days() || read(rateField) != view.interest();
    }

    private boolean valid() {
        long amount = read(amountField), days = read(daysField), rate = read(rateField);
        return amount > 0 && days >= 1 && days <= 365 && rate >= 0 && rate <= 100;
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
            int half = (W - PAD * 2 - 6) / 2, by = py + BTN_Y;
            if (over(mx, my, px + PAD, by, half, BTN_H)) {
                if (valid()) {
                    NotchWidgets.click();
                    NotchPacketsClient.sendLoanDecide(view.id(), true, messageField.getValue().trim(),
                            read(amountField), (int) read(daysField), (int) read(rateField));
                    this.onClose();
                }
                return true;
            }
            if (over(mx, my, px + PAD + half + 6, by, half, BTN_H)) {
                NotchWidgets.click();
                NotchPacketsClient.sendLoanDecide(view.id(), false, messageField.getValue().trim(),
                        view.amount(), view.days(), view.interest());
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
