package net.fugginbeenus.notchcurrency.client;

import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

public final class BankTabs {

    public static final int H = 24, TALL = 200 + H;
    private static final int TAB_Y = 18, TAB_H = 16, GAP = 4;
    private static final String[] LABELS = {"Account", "Loans", "Faction"};
    private static State armed;
    private static long armedAt;

    public record State(int mask, int active, String lender) {
        boolean has(int tab) { return (mask & (1 << tab)) != 0; }
        int count() { return Integer.bitCount(mask & 7); }
    }

    private BankTabs() {}

    public static void arm(State state) {
        armed = state;
        armedAt = System.currentTimeMillis();
    }

    @Nullable
    private static State peek() {
        State s = armed;
        return s != null && s.count() > 1 && System.currentTimeMillis() - armedAt < 3000 ? s : null;
    }

    public static int extra() {
        return peek() == null ? 0 : H;
    }

    @Nullable
    public static State take() {
        State s = peek();
        armed = null;
        return s;
    }

    public static void draw(GuiGraphics ctx, Font font, State s, int panelX, int panelTop, int panelW,
                            int mouseX, int mouseY) {
        int w = tabW(s), x = startX(s, panelX, panelW, w), y = panelTop + TAB_Y;
        for (int tab = 0; tab < LABELS.length; tab++) {
            if (!s.has(tab)) continue;
            boolean active = tab == s.active();
            NotchWidgets.tab(ctx, font, x, y, w, TAB_H, LABELS[tab], active,
                    !active && over(mouseX, mouseY, x, y, w, TAB_H));
            x += w + GAP;
        }
    }

    public static boolean click(State s, int panelX, int panelTop, int panelW, int mouseX, int mouseY) {
        int w = tabW(s), x = startX(s, panelX, panelW, w), y = panelTop + TAB_Y;
        for (int tab = 0; tab < LABELS.length; tab++) {
            if (!s.has(tab)) continue;
            if (tab != s.active() && over(mouseX, mouseY, x, y, w, TAB_H)) {
                NotchWidgets.click();
                NotchPacketsClient.sendBankTab(tab);
                return true;
            }
            x += w + GAP;
        }
        return false;
    }

    private static int tabW(State s) {
        return s.count() >= 3 ? 50 : 78;
    }

    private static int startX(State s, int panelX, int panelW, int w) {
        int n = s.count();
        return panelX + (panelW - (n * w + (n - 1) * GAP)) / 2;
    }

    private static boolean over(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
