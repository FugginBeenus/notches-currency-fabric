package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.core.CurrencyText;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class LoanAppsScreen extends Screen {

    public record Row(UUID id, String applicant, long amount, int days, String lender) {}

    private static final int W = 220, PAD = 10, ROW_H = 30, ROWS = 5;

    private final List<Row> rows;
    private int px, py, h, scroll;

    public LoanAppsScreen(List<Row> rows) {
        super(Component.literal("Loan Applications"));
        this.rows = rows;
    }

    private int shown() {
        return Math.min(ROWS, Math.max(0, rows.size() - scroll));
    }

    @Override
    protected void init() {
        h = 31 + Math.min(ROWS, rows.size()) * ROW_H + (rows.size() > ROWS ? 20 : 0);
        px = (this.width - W) / 2;
        py = (this.height - h) / 2;
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        NotchWidgets.panel(ctx, px, py, W, h);
        NotchWidgets.title(ctx, this.font, "Loan Applications", px + W / 2, py + 8, NotchWidgets.Plate.PARCHMENT);
        for (int i = 0; i < shown(); i++) {
            Row r = rows.get(i + scroll);
            int ry = py + 24 + i * ROW_H;
            NotchWidgets.neutralButton(ctx, this.font, px + PAD, ry, W - PAD * 2, ROW_H - 3, "",
                    over(mouseX, mouseY, px + PAD, ry, W - PAD * 2, ROW_H - 3));
            int tw = W - PAD * 2 - 10;
            ctx.drawString(this.font, NotchWidgets.fit(this.font, r.applicant() + " asks for "
                    + String.format(java.util.Locale.ROOT, "%,d", r.amount()) + " " + CurrencyText.word(), tw),
                    px + PAD + 5, ry + 5, NotchTheme.TEXT_DARK, false);
            ctx.drawString(this.font, NotchWidgets.fit(this.font, r.days() + " days, to " + r.lender(), tw),
                    px + PAD + 5, ry + 15, NotchTheme.TEXT_MUTED, false);
        }
        if (rows.size() > ROWS) {
            int y = py + h - 20;
            NotchWidgets.pager(ctx, this.font, px + W / 2 - 38, px + W / 2 + 24, y, 14, 13, scroll / ROWS + 1,
                    NotchWidgets.pages(rows.size(), ROWS),
                    over(mouseX, mouseY, px + W / 2 - 38, y, 14, 13), over(mouseX, mouseY, px + W / 2 + 24, y, 14, 13));
        }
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
            for (int i = 0; i < shown(); i++) {
                int ry = py + 24 + i * ROW_H;
                if (over(mx, my, px + PAD, ry, W - PAD * 2, ROW_H - 3)) {
                    NotchWidgets.click();
                    NotchPacketsClient.sendLoanAppOpen(rows.get(i + scroll).id());
                    return true;
                }
            }
            if (rows.size() > ROWS) {
                int y = py + h - 20;
                if (over(mx, my, px + W / 2 - 38, y, 14, 13) && scroll > 0) {
                    scroll -= ROWS;
                    return true;
                }
                if (over(mx, my, px + W / 2 + 24, y, 14, 13) && scroll + ROWS < rows.size()) {
                    scroll += ROWS;
                    return true;
                }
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
