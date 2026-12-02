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

import java.util.UUID;

public class LoanTermsScreen extends Screen {

    public record Terms(UUID npc, long limit, int days, int interest, long serverLimit, int serverDays,
                        int serverInterest, boolean canSet) {}

    private static final int W = 200, H = 150, PAD = 12, FIELD_X = 92, BTN_H = 16;

    private final Terms terms;
    private int px, py;
    private EditBox limitField, daysField, interestField;

    public LoanTermsScreen(Terms terms) {
        super(Component.literal("Loan Terms"));
        this.terms = terms;
    }

    @Override
    protected void init() {
        px = (this.width - W) / 2;
        py = (this.height - H) / 2;
        limitField = field(py + 52, 10, terms.limit(), terms.serverLimit());
        daysField = field(py + 74, 3, terms.days(), terms.serverDays());
        interestField = field(py + 96, 3, terms.interest(), terms.serverInterest());
        if (terms.canSet()) setInitialFocus(limitField);
    }

    private EditBox field(int y, int max, long value, long serverValue) {
        EditBox box = new EditBox(this.font, px + FIELD_X + 4, y, W - FIELD_X - PAD - 8, 10, Component.empty());
        box.setMaxLength(max);
        box.setBordered(false);
        box.setHint(Component.literal(String.valueOf(serverValue)).withStyle(ChatFormatting.DARK_GRAY));
        net.fugginbeenus.notchcurrency.compat.Render.setFilter(box, s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        if (value >= 0) box.setValue(String.valueOf(value));
        box.setEditable(terms.canSet());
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
        NotchWidgets.title(ctx, this.font, "Loan Terms", px + W / 2, py + 8, NotchWidgets.Plate.BRASS);
        NotchWidgets.centerText(ctx, this.font, "Loans up to these are instant.", px + W / 2, py + 22,
                NotchTheme.TEXT_MUTED, false);
        NotchWidgets.centerText(ctx, this.font, "Empty uses the server's number.", px + W / 2, py + 32,
                NotchTheme.TEXT_MUTED, false);
        row(ctx, "Limit", py + 52);
        row(ctx, "Days", py + 74);
        row(ctx, "Interest %", py + 96);
        int third = (W - PAD * 2 - 8) / 3, by = py + 124;
        if (terms.canSet()) {
            NotchWidgets.primaryButton(ctx, this.font, px + PAD, by, third, BTN_H, "Save",
                    over(mouseX, mouseY, px + PAD, by, third, BTN_H));
            NotchWidgets.neutralButton(ctx, this.font, px + PAD + third + 4, by, third, BTN_H, "Server",
                    over(mouseX, mouseY, px + PAD + third + 4, by, third, BTN_H));
        } else {
            NotchWidgets.centerText(ctx, this.font, "You can only look at these.", px + W / 2, py + 111,
                    NotchTheme.TEXT_MUTED, false);
        }
        NotchWidgets.neutralButton(ctx, this.font, px + PAD + (third + 4) * 2, by, third, BTN_H, "Back",
                over(mouseX, mouseY, px + PAD + (third + 4) * 2, by, third, BTN_H));
        //? if >=26.1 {
        /*super.extractRenderState(ctx, mouseX, mouseY, delta);
        *///?} else {
        super.render(ctx, mouseX, mouseY, delta);
        //?}
    }

    private void row(GuiGraphics ctx, String label, int y) {
        ctx.drawString(this.font, label, px + PAD, y, NotchTheme.TEXT_DARK, false);
        NotchWidgets.inset(ctx, px + FIELD_X, y - 4, W - FIELD_X - PAD, 15, NotchTheme.DEEP);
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
            int third = (W - PAD * 2 - 8) / 3, by = py + 124;
            if (terms.canSet() && over(mx, my, px + PAD, by, third, BTN_H)) {
                NotchWidgets.click();
                NotchPacketsClient.sendLoanTermsSet(terms.npc(), number(limitField.getValue()),
                        (int) number(daysField.getValue()), (int) number(interestField.getValue()));
                NotchPacketsClient.sendNpcEditorReopen(terms.npc(), 2);
                return true;
            }
            if (terms.canSet() && over(mx, my, px + PAD + third + 4, by, third, BTN_H)) {
                NotchWidgets.click();
                limitField.setValue("");
                daysField.setValue("");
                interestField.setValue("");
                return true;
            }
            if (over(mx, my, px + PAD + (third + 4) * 2, by, third, BTN_H)) {
                NotchWidgets.click();
                NotchPacketsClient.sendNpcEditorReopen(terms.npc(), 2);
                return true;
            }
        }
        //? if >=1.21.11 {
        /*return super.mouseClicked(event, doubleClick);
        *///?} else {
        return super.mouseClicked(mouseX, mouseY, button);
        //?}
    }

    private static long number(String s) {
        try {
            return s == null || s.isBlank() ? -1 : Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return -1;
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
