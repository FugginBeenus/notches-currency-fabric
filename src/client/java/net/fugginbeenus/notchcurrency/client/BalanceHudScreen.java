package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.compat.GuiScale;
import net.fugginbeenus.notchcurrency.compat.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class BalanceHudScreen extends Screen implements GuiScale.Native {

    public interface Target {
        String anchor();
        int offsetX();
        int offsetY();
        void save(String anchor, int offsetX, int offsetY);
    }

    private static final int PW = 220, BTN_H = 16, SNAP = 6, LIMIT = 4000, BOX_H = 12;

    private final Screen parent;
    private final Target target;
    private String anchor;
    private int offX, offY;
    private boolean dragging;
    private int dragX, dragY, grabX, grabY;

    public BalanceHudScreen(Screen parent, Target target) {
        super(Component.literal("Move the balance"));
        this.parent = parent;
        this.target = target;
        String a = target.anchor();
        this.anchor = NotchHud.isAuto(a) ? NotchHud.AUTO : a;
        this.offX = target.offsetX();
        this.offY = target.offsetY();
    }

    private boolean inWorld() {
        return this.minecraft != null && this.minecraft.level != null && this.minecraft.player != null;
    }

    private String text() {
        return inWorld() ? String.valueOf(NotchHud.getBalance()) : "1234";
    }

    private int coinW() {
        return NotchHud.width(this.font, text());
    }

    private int autoRow() {
        Integer row = inWorld() ? NotchHud.autoRowY(this.minecraft, this.height) : null;
        return row != null ? row : this.height - 39 - NotchHud.ROW_H;
    }

    private int[] spot() {
        if (dragging) return new int[]{dragX, dragY};
        return NotchHud.place(anchor, offX, offY, this.width, this.height, coinW(), autoRow());
    }

    private int[] autoSpot() {
        return NotchHud.place(NotchHud.AUTO, 0, 0, this.width, this.height, coinW(), autoRow());
    }

    private int pw() { return Math.min(PW, this.width - 8); }
    private int ph() { return inWorld() ? 75 : 86; }
    private int px() { return (this.width - pw()) / 2; }

    private int py() {
        int[] at = spot();
        int ph = ph(), mid = this.height / 2 - ph / 2;
        int y = at[1] + NotchHud.TEXT_H / 2 >= this.height / 2
                ? Math.min(mid - 30, at[1] - 10 - ph)
                : Math.max(mid + 30, at[1] + NotchHud.TEXT_H + 10);
        return Math.max(10, Math.min(y, this.height - ph - 4));
    }

    private int btnY() { return py() + ph() - BTN_H - 8; }
    private int btnW() { return (pw() - 32) / 3; }
    private int btnX(int i) { return px() + 10 + i * (btnW() + 6); }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        boolean world = inWorld();
        if (!world) {
            //? if >=26.1 {
            /*if (this.minecraft != null && this.minecraft.level == null) extractPanorama(ctx, delta);
            renderTransparentBackground(ctx);
            *///?} elif >=1.21 {
            /*if (this.minecraft != null && this.minecraft.level == null) renderPanorama(ctx, delta);
            renderTransparentBackground(ctx);
            *///?} else {
            renderBackground(ctx);
            //?}
            guides(ctx);
        }

        int w = coinW();
        int[] at = spot();
        if (dragging) {
            int[] a = autoSpot();
            if (a[0] != at[0] || a[1] != at[1]) {
                NotchWidgets.outline(ctx, a[0] - 2, a[1] - 2, w + 4, BOX_H, 0x90F3B93F);
            }
        } else {
            panel(ctx, mouseX, mouseY, world);
        }

        boolean lit = dragging || overCoin(mouseX, mouseY);
        ctx.fill(at[0] - 2, at[1] - 2, at[0] + w + 2, at[1] - 2 + BOX_H, 0x70000000);
        NotchWidgets.outline(ctx, at[0] - 2, at[1] - 2, w + 4, BOX_H, lit ? NotchTheme.ACCENT_GOLD : 0xB0FFFFFF);
        NotchHud.draw(ctx, this.font, text(), at[0], at[1]);
    }

    private void panel(GuiGraphics ctx, int mouseX, int mouseY, boolean world) {
        int px = px(), py = py(), pw = pw(), cx = px + pw / 2, max = pw - 16;
        NotchWidgets.panel(ctx, px, py, pw, ph());
        NotchWidgets.title(ctx, this.font, "Move the balance", cx, py + 7, NotchWidgets.Plate.STEEL);
        line(ctx, "Drag the coin to a new spot.", cx, py + 14, max, NotchTheme.TEXT_DARK);
        line(ctx, "Arrow keys move it. Shift moves 10.", cx, py + 25, max, NotchTheme.TEXT_MUTED);
        line(ctx, "Spot: " + NotchHud.spotName(anchor) + "  (X " + offX + ", Y " + offY + ")",
                cx, py + 38, max, NotchTheme.TEXT_DARK);
        if (!world) line(ctx, "Join a world to see your real HUD.", cx, py + 49, max, NotchTheme.TEXT_MUTED);

        int by = btnY(), bw = btnW();
        NotchWidgets.neutralButton(ctx, this.font, btnX(0), by, bw, BTN_H, "Reset",
                hit(mouseX, mouseY, btnX(0), by, bw, BTN_H));
        NotchWidgets.neutralButton(ctx, this.font, btnX(1), by, bw, BTN_H, "Cancel",
                hit(mouseX, mouseY, btnX(1), by, bw, BTN_H));
        NotchWidgets.primaryButton(ctx, this.font, btnX(2), by, bw, BTN_H, "Save",
                hit(mouseX, mouseY, btnX(2), by, bw, BTN_H));
    }

    private void line(GuiGraphics ctx, String s, int cx, int y, int max, int color) {
        NotchWidgets.centerText(ctx, this.font, NotchWidgets.fit(this.font, s, max), cx, y, color, false);
    }

    private void guides(GuiGraphics ctx) {
        int cx = this.width / 2, b = this.height;
        guide(ctx, cx - 91, b - 22, 182, 22);
        guide(ctx, cx - 91, b - 39, 81, 9);
        guide(ctx, cx + 10, b - 39, 81, 9);
    }

    private static void guide(GuiGraphics ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, 0x50000000);
        NotchWidgets.outline(ctx, x, y, w, h, 0x60FFFFFF);
    }

    private boolean overCoin(double mx, double my) {
        int[] at = spot();
        return hit(mx, my, at[0] - 2, at[1] - 2, coinW() + 4, BOX_H);
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void settle(int x, int y) {
        int[] a = autoSpot();
        if (Math.abs(x - a[0]) <= SNAP && Math.abs(y - a[1]) <= SNAP) {
            anchor = NotchHud.AUTO;
            offX = 0;
            offY = 0;
            return;
        }
        int cx = x + coinW() / 2, cy = y + NotchHud.TEXT_H / 2;
        String side = Math.abs(cx - this.width / 2) <= 101 ? "CENTER" : cx < this.width / 2 ? "LEFT" : "RIGHT";
        anchor = (cy < this.height / 2 ? "TOP_" : "BOTTOM_") + side;
        keep(x, y);
    }

    private void keep(int x, int y) {
        int[] o = NotchHud.offsets(anchor, x, y, this.width, this.height, coinW(), autoRow());
        offX = Math.max(-LIMIT, Math.min(LIMIT, o[0]));
        offY = Math.max(-LIMIT, Math.min(LIMIT, o[1]));
    }

    private void nudge(int dx, int dy) {
        int[] at = spot();
        keep(Math.max(0, Math.min(at[0] + dx, this.width - coinW())),
                Math.max(0, Math.min(at[1] + dy, this.height - NotchHud.TEXT_H)));
    }

    private void save() {
        target.save(anchor, offX, offY);
        onClose();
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
            if (overCoin(mouseX, mouseY)) {
                int[] at = spot();
                dragging = true;
                dragX = at[0];
                dragY = at[1];
                grabX = (int) mouseX - at[0];
                grabY = (int) mouseY - at[1];
                return true;
            }
            int by = btnY(), bw = btnW();
            if (hit(mouseX, mouseY, btnX(0), by, bw, BTN_H)) {
                NotchWidgets.click();
                anchor = NotchHud.AUTO;
                offX = 0;
                offY = 0;
                return true;
            }
            if (hit(mouseX, mouseY, btnX(1), by, bw, BTN_H)) {
                NotchWidgets.click();
                onClose();
                return true;
            }
            if (hit(mouseX, mouseY, btnX(2), by, bw, BTN_H)) {
                NotchWidgets.click();
                save();
                return true;
            }
        }
        //? if >=1.21.11 {
        /*return super.mouseClicked(event, doubleClick);
        *///?} else {
        return super.mouseClicked(mouseX, mouseY, button);
        //?}
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        double mouseX = event.x(), mouseY = event.y();
    *///?} else {
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
    //?}
        if (dragging) {
            int x = Math.max(0, Math.min((int) mouseX - grabX, this.width - coinW()));
            int y = Math.max(0, Math.min((int) mouseY - grabY, this.height - NotchHud.TEXT_H));
            int[] a = autoSpot();
            if (Math.abs(x - a[0]) <= SNAP && Math.abs(y - a[1]) <= SNAP) {
                x = a[0];
                y = a[1];
            }
            dragX = x;
            dragY = y;
            return true;
        }
        //? if >=1.21.11 {
        /*return super.mouseDragged(event, dx, dy);
        *///?} else {
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
        //?}
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
    *///?} else {
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
    //?}
        if (dragging) {
            dragging = false;
            settle(dragX, dragY);
            NotchWidgets.tick();
            return true;
        }
        //? if >=1.21.11 {
        /*return super.mouseReleased(event);
        *///?} else {
        return super.mouseReleased(mouseX, mouseY, button);
        //?}
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int keyCode = event.key();
    *///?} else {
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    //?}
        if (!dragging) {
            if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER) {
                NotchWidgets.click();
                save();
                return true;
            }
            int step = Render.shiftDown() ? 10 : 1;
            int dx = keyCode == InputConstants.KEY_LEFT ? -step : keyCode == InputConstants.KEY_RIGHT ? step : 0;
            int dy = keyCode == InputConstants.KEY_UP ? -step : keyCode == InputConstants.KEY_DOWN ? step : 0;
            if (dx != 0 || dy != 0) {
                nudge(dx, dy);
                return true;
            }
        }
        //? if >=1.21.11 {
        /*return super.keyPressed(event);
        *///?} else {
        return super.keyPressed(keyCode, scanCode, modifiers);
        //?}
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) this.minecraft.setScreen(parent);
    }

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
