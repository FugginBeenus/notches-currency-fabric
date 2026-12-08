package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.compat.Colors;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FactionBankScreen extends Screen {

    private static final int W = 176, H = 126, PAD = 12, BTN_W = W - PAD * 2, BTN_Y = 98, BTN_H = 18, APPS_Y = 122, APPS_H = 16;

    private final String name;
    private final ChatFormatting color;
    private final long balance;
    private final boolean canDeposit;
    private final boolean canWithdraw;
    private final int waiting;
    private final int h;
    private final BankTabs.State tabs;
    private final int tabsH;
    private int px, py;
    private EditBox amountField;

    public FactionBankScreen(String name, String color, long balance, boolean canDeposit, boolean canWithdraw,
                             int waiting) {
        super(Component.literal("Faction Bank"));
        this.name = name;
        ChatFormatting parsed = Colors.byName(color);
        this.color = parsed == null ? ChatFormatting.WHITE : parsed;
        this.balance = balance;
        this.canDeposit = canDeposit;
        this.canWithdraw = canWithdraw;
        this.waiting = waiting;
        this.h = waiting >= 0 ? H + 22 : H;
        this.tabs = BankTabs.take();
        this.tabsH = tabs == null ? 0 : BankTabs.H;
    }

    @Override
    protected void init() {
        px = (this.width - W) / 2;
        py = (tabs != null ? (this.height - BankTabs.TALL) / 2 : (this.height - h) / 2) + tabsH;
        amountField = new EditBox(this.font, px + PAD + 4, py + 80, BTN_W - 8, 10, Component.literal("Amount"));
        amountField.setMaxLength(12);
        amountField.setBordered(false);
        amountField.setTextColor(NotchWidgets.COIN_GOLD);
        amountField.setHint(Component.literal("how many").withStyle(ChatFormatting.DARK_GRAY));
        net.fugginbeenus.notchcurrency.compat.Render.setFilter(amountField, s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        addRenderableWidget(amountField);
        setInitialFocus(amountField);
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        NotchWidgets.panel(ctx, px, py - tabsH, W, h + tabsH);
        NotchWidgets.title(ctx, this.font, tabs != null ? "Bank" : "Faction Bank", px + W / 2, py - tabsH + 8, NotchWidgets.Plate.BRASS);
        if (tabs != null) BankTabs.draw(ctx, this.font, tabs, px, py - tabsH, W, mouseX, mouseY);

        ctx.drawCenteredString(this.font, Component.literal(NotchWidgets.fit(this.font, name, W - 16)).withStyle(color), px + W / 2, py + 18, 0xFFFFFFFF);
        NotchWidgets.centerText(ctx, this.font, "In the bank", px + W / 2, py + 34, NotchTheme.TEXT_MUTED, false);
        int cw = NotchWidgets.coinFieldWidth(this.font, balance);
        NotchWidgets.coinField(ctx, this.font, NotchWidgets.coinStack(), px + W / 2 - cw / 2, py + 44, balance,
                NotchWidgets.COIN_GOLD);

        ctx.drawString(this.font, "Amount:", px + PAD, py + 66, NotchTheme.TEXT_DARK, false);
        NotchWidgets.inset(ctx, px + PAD, py + 76, BTN_W, 15, NotchTheme.DEEP);

        int half = (BTN_W - 6) / 2;
        int y = py + BTN_Y;
        if (canDeposit && canWithdraw) {
            NotchWidgets.primaryButton(ctx, this.font, px + PAD, y, half, BTN_H, "Deposit",
                    over(mouseX, mouseY, px + PAD, y, half, BTN_H));
            NotchWidgets.goldButton(ctx, this.font, px + PAD + half + 6, y, half, BTN_H, "Withdraw",
                    over(mouseX, mouseY, px + PAD + half + 6, y, half, BTN_H));
        } else if (canDeposit) {
            NotchWidgets.primaryButton(ctx, this.font, px + PAD, y, BTN_W, BTN_H, "Deposit",
                    over(mouseX, mouseY, px + PAD, y, BTN_W, BTN_H));
        } else if (canWithdraw) {
            NotchWidgets.goldButton(ctx, this.font, px + PAD, y, BTN_W, BTN_H, "Withdraw",
                    over(mouseX, mouseY, px + PAD, y, BTN_W, BTN_H));
        }
        if (waiting >= 0) {
            NotchWidgets.neutralButton(ctx, this.font, px + PAD, py + APPS_Y, BTN_W, APPS_H,
                    "Loan applications (" + waiting + ")", over(mouseX, mouseY, px + PAD, py + APPS_Y, BTN_W, APPS_H));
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
            if (tabs != null && BankTabs.click(tabs, px, py - tabsH, W, mx, my)) return true;
            if (waiting >= 0 && over(mx, my, px + PAD, py + APPS_Y, BTN_W, APPS_H)) {
                NotchWidgets.click();
                NotchPacketsClient.sendLoanAppsOpen();
                return true;
            }
            int half = (BTN_W - 6) / 2;
            int y = py + BTN_Y;
            boolean both = canDeposit && canWithdraw;
            boolean deposit = canDeposit && over(mx, my, px + PAD, y, both ? half : BTN_W, BTN_H);
            boolean withdraw = canWithdraw && (both
                    ? over(mx, my, px + PAD + half + 6, y, half, BTN_H)
                    : !canDeposit && over(mx, my, px + PAD, y, BTN_W, BTN_H));
            if (deposit || withdraw) {
                String amount = amountField.getValue().trim();
                if (amount.matches("[0-9]{1,12}") && Long.parseLong(amount) > 0) {
                    NotchWidgets.click();
                    NotchPacketsClient.sendFactionBankAction(deposit ? 0 : 1, Long.parseLong(amount));
                }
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
