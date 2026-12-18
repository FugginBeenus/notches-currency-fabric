package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.compat.NetClient;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.economy.loan.LoanScreenHandler;
import net.fugginbeenus.notchcurrency.net.NotchPackets;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class LoanScreen extends AbstractContainerScreen<LoanScreenHandler> {

    private static final int W = 176, H = 184;
    private static final int FIELD_X = 56, FIELD_Y = 119, FIELD_W = 108;
    private static final int BORROW_X = 12, REPAY_X = 92, BTN_Y = 140, BTN_W = 72, BTN_H = 16;
    private static final int ALL_X = 12, ALL_Y = 160, ALL_W = 152, ALL_H = 14;

    private EditBox amountField;
    private final BankTabs.State tabs;
    private final int tabsH;

    public LoanScreen(LoanScreenHandler handler, Inventory inv, Component title) {
        //? if >=26.1 {
        /*super(handler, inv, title, W, H + BankTabs.extra());
        *///?} else {
        super(handler, inv, title);
        this.imageWidth = W;
        this.imageHeight = H + BankTabs.extra();
        //?}
        this.tabs = BankTabs.take();
        this.tabsH = this.imageHeight - H;
        this.titleLabelX = -1000;
        this.inventoryLabelX = -1000;
    }

    @Override
    protected void init() {
        super.init();
        if (tabs != null) this.topPos = (this.height - BankTabs.TALL) / 2 + tabsH;
        amountField = new EditBox(this.font, this.leftPos + FIELD_X + 18, this.topPos + FIELD_Y + 5,
                FIELD_W - 21, 9, Component.literal("Amount"));
        amountField.setMaxLength(12);
        amountField.setBordered(false);
        amountField.setTextColor(NotchWidgets.COIN_GOLD);
        amountField.setHint(Component.literal("amount").withStyle(ChatFormatting.DARK_GRAY));
        net.fugginbeenus.notchcurrency.compat.Render.setFilter(amountField, s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        addRenderableWidget(amountField);
        setInitialFocus(amountField);
    }

    //? if >=26.1 {
    /*@Override
    public void extractContents(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    protected void renderBg(GuiGraphics ctx, float delta, int mouseX, int mouseY) {
    //?}
        final int x = this.leftPos, y = this.topPos;
        NotchWidgets.panel(ctx, x, y - tabsH, W, H + tabsH);
        NotchWidgets.title(ctx, this.font, tabs != null ? "Bank" : "Loans", x + W / 2, y - tabsH + 8, NotchWidgets.Plate.BRASS);
        if (tabs != null) BankTabs.draw(ctx, this.font, tabs, x, y - tabsH, W, mouseX, mouseY);

        if (menu.prop(LoanScreenHandler.P_ENABLED) == 0) {
            NotchWidgets.centerText(ctx, this.font, "Loans are disabled.", x + W / 2, y + 40, NotchTheme.TEXT_MUTED, false);
            return;
        }

        long debt = menu.prop(LoanScreenHandler.P_DEBT) & 0xFFFFFFFFL;
        long max = menu.prop(LoanScreenHandler.P_MAX) & 0xFFFFFFFFL;
        int interest = menu.prop(LoanScreenHandler.P_INTEREST);
        int term = menu.prop(LoanScreenHandler.P_TERM);
        int daysLeft = menu.prop(LoanScreenHandler.P_DAYS_LEFT);

        moneyRow(ctx, "You owe", debt, y + 21);
        moneyRow(ctx, "Borrowing limit", max, y + 39);
        int lendable = menu.prop(LoanScreenHandler.P_LENDABLE);
        String lender = lender();
        if (lendable >= 0) {
            String bank = lender.startsWith("the ") ? lender.substring(4) : lender;
            moneyRow(ctx, bank.isEmpty() ? bank : Character.toUpperCase(bank.charAt(0)) + bank.substring(1), lendable, y + 57);
        } else {
            ctx.drawString(this.font, "From " + lender, x + 12, y + 62, NotchTheme.TEXT_DARK, false);
        }
        ctx.drawString(this.font, "Interest: " + interest + "% per cycle", x + 12, y + 76, NotchTheme.TEXT_DARK, false);
        ctx.drawString(this.font, "Term: " + term + " days", x + 12, y + 88, NotchTheme.TEXT_DARK, false);

        if (menu.prop(LoanScreenHandler.P_MEMBER) == 0) {
            ctx.drawString(this.font, "Only members can borrow here.", x + 12, y + 100, NotchTheme.TEXT_RED, false);
        } else if (menu.prop(LoanScreenHandler.P_LENDER_HERE) == 0) {
            ctx.drawString(this.font, "You owe another lender.", x + 12, y + 100, NotchTheme.TEXT_RED, false);
        } else if (debt <= 0 && requests() && app() == LoanScreenHandler.APP_PENDING) {
            ctx.drawString(this.font, "Your application is waiting.", x + 12, y + 100, NotchTheme.TEXT_MUTED, false);
        } else if (debt <= 0 && requests() && app() == LoanScreenHandler.APP_APPROVED) {
            ctx.drawString(this.font, "Approved! Check your mail.", x + 12, y + 100, NotchTheme.GREEN_LO, false);
        } else if (debt <= 0 && requests() && app() == LoanScreenHandler.APP_OFFERED) {
            ctx.drawString(this.font, "You got an offer in the mail.", x + 12, y + 100, NotchTheme.GREEN_LO, false);
        } else if (debt <= 0) {
            ctx.drawString(this.font, "No active loan.", x + 12, y + 100, NotchTheme.TEXT_MUTED, false);
        } else if (daysLeft <= 0) {
            ctx.drawString(this.font, Component.literal("⚠ OVERDUE - penalty interest!").withStyle(ChatFormatting.RED), x + 12, y + 100, 0xFFFFFFFF, false);
        } else {
            ctx.drawString(this.font, "Due in " + daysLeft + " day" + (daysLeft == 1 ? "" : "s"), x + 12, y + 100, NotchTheme.TEXT_MUTED, false);
        }

        NotchWidgets.divider(ctx, x + 8, y + 113, W - 16);

        ctx.drawString(this.font, "Amount:", x + 12, y + FIELD_Y + 5, NotchTheme.TEXT_DARK, false);
        NotchWidgets.coinInput(ctx, x + FIELD_X, y + FIELD_Y, FIELD_W);

        if (canBorrow()) {
            NotchWidgets.primaryButton(ctx, this.font, x + BORROW_X, y + BTN_Y, BTN_W, BTN_H, "Borrow",
                    over(mouseX, mouseY, x + BORROW_X, y + BTN_Y, BTN_W, BTN_H));
        } else {
            NotchWidgets.disabledButton(ctx, x + BORROW_X, y + BTN_Y, BTN_W, BTN_H);
            NotchWidgets.centerText(ctx, this.font, "Borrow", x + BORROW_X + BTN_W / 2, y + BTN_Y + 4, 0xFF6E6E6E, false);
        }
        NotchWidgets.primaryButton(ctx, this.font, x + REPAY_X, y + BTN_Y, BTN_W, BTN_H, "Repay",
                over(mouseX, mouseY, x + REPAY_X, y + BTN_Y, BTN_W, BTN_H));
        if (requests()) {
            NotchWidgets.neutralButton(ctx, this.font, x + ALL_X, y + ALL_Y, BTN_W, ALL_H, "Repay all",
                    over(mouseX, mouseY, x + ALL_X, y + ALL_Y, BTN_W, ALL_H));
            int app = app();
            boolean hov = over(mouseX, mouseY, x + REPAY_X, y + ALL_Y, BTN_W, ALL_H);
            if (app == LoanScreenHandler.APP_PENDING) {
                NotchWidgets.neutralButton(ctx, this.font, x + REPAY_X, y + ALL_Y, BTN_W, ALL_H, "Take back", hov);
            } else if (app == LoanScreenHandler.APP_NONE && canAsk(debt)) {
                NotchWidgets.neutralButton(ctx, this.font, x + REPAY_X, y + ALL_Y, BTN_W, ALL_H, "Ask for more", hov);
            } else {
                NotchWidgets.disabledButton(ctx, x + REPAY_X, y + ALL_Y, BTN_W, ALL_H);
                boolean mail = app == LoanScreenHandler.APP_APPROVED || app == LoanScreenHandler.APP_OFFERED;
                NotchWidgets.centerText(ctx, this.font, mail ? "In the mail" : "Ask for more",
                        x + REPAY_X + BTN_W / 2, y + ALL_Y + 3, 0xFF6E6E6E, false);
            }
        } else {
            NotchWidgets.neutralButton(ctx, this.font, x + ALL_X, y + ALL_Y, ALL_W, ALL_H, "Repay Everything",
                    over(mouseX, mouseY, x + ALL_X, y + ALL_Y, ALL_W, ALL_H));
        }
        //? if >=26.1 {
        /*
        super.extractContents(ctx, mouseX, mouseY, delta);
        *///?}
    }

    private void moneyRow(GuiGraphics ctx, String label, long amount, int ry) {
        String text = String.format(java.util.Locale.ROOT, "%,d", amount);
        int w = 18 + this.font.width(text) - 1 + 4;
        int room = W - 24 - w - 4;
        if (this.font.width(label) > room) label = this.font.plainSubstrByWidth(label, room - this.font.width("...")) + "...";
        ctx.drawString(this.font, label, this.leftPos + 12, ry + 5, NotchTheme.TEXT_DARK, false);
        NotchWidgets.coinField(ctx, this.font, this.leftPos + W - 12 - w, ry, text, NotchWidgets.COIN_GOLD);
    }

    private String lender() {
        return tabs != null && !tabs.lender().isEmpty() ? tabs.lender() : "the server";
    }

    private boolean requests() {
        return menu.prop(LoanScreenHandler.P_REQUESTS) == 1;
    }

    private int app() {
        return menu.prop(LoanScreenHandler.P_APP);
    }

    private boolean canAsk(long debt) {
        return canBorrow() && debt <= 0;
    }

    private void openApply() {
        long max = menu.prop(LoanScreenHandler.P_MAX) & 0xFFFFFFFFL;
        int term = menu.prop(LoanScreenHandler.P_TERM), interest = menu.prop(LoanScreenHandler.P_INTEREST);
        String lender = lender();
        boolean fromBanker = tabs != null;
        net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) player.connection.send(
                new net.minecraft.network.protocol.game.ServerboundContainerClosePacket(menu.containerId));
        net.fugginbeenus.notchcurrency.net.NotchPacketsClient.openPlain(
                new LoanApplyScreen(max, term, interest, lender, fromBanker));
    }

    private boolean canBorrow() {
        return menu.prop(LoanScreenHandler.P_MEMBER) == 1 && menu.prop(LoanScreenHandler.P_LENDER_HERE) == 1;
    }

    private boolean over(int mx, int my, int bx, int by, int bw, int bh) {
        return mx >= bx && mx < bx + bw && my >= by && my < by + bh;
    }

    @Override
    protected void renderLabels(GuiGraphics ctx, int mouseX, int mouseY) {
    }

    //? if >=1.21.11 {
    /*@Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        return mouseX < left || mouseY < top - tabsH || mouseX >= left + W || mouseY >= top + H;
    }
    *///?} else {
    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        return mouseX < left || mouseY < top - tabsH || mouseX >= left + W || mouseY >= top + H;
    }
    //?}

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
            if (tabs != null && BankTabs.click(tabs, this.leftPos, this.topPos - tabsH, W, mx, my)) return true;
            if (over(mx, my, this.leftPos + BORROW_X, this.topPos + BTN_Y, BTN_W, BTN_H)) {
                if (canBorrow()) { NotchWidgets.click(); send(0, amount()); }
                return true;
            }
            if (over(mx, my, this.leftPos + REPAY_X, this.topPos + BTN_Y, BTN_W, BTN_H)) { NotchWidgets.click(); send(1, amount()); return true; }
            if (requests()) {
                if (over(mx, my, this.leftPos + ALL_X, this.topPos + ALL_Y, BTN_W, ALL_H)) { NotchWidgets.click(); send(1, 0); return true; }
                if (over(mx, my, this.leftPos + REPAY_X, this.topPos + ALL_Y, BTN_W, ALL_H)) {
                    long debt = menu.prop(LoanScreenHandler.P_DEBT) & 0xFFFFFFFFL;
                    if (app() == LoanScreenHandler.APP_PENDING) {
                        NotchWidgets.click();
                        net.fugginbeenus.notchcurrency.net.NotchPacketsClient.sendLoanWithdraw();
                    } else if (app() == LoanScreenHandler.APP_NONE && canAsk(debt)) {
                        NotchWidgets.click();
                        openApply();
                    }
                    return true;
                }
            } else if (over(mx, my, this.leftPos + ALL_X, this.topPos + ALL_Y, ALL_W, ALL_H)) { NotchWidgets.click(); send(1, 0); return true; }
        }
        //? if >=1.21.11 {
        /*return super.mouseClicked(event, doubleClick);
        *///?} else {
        return super.mouseClicked(mouseX, mouseY, button);
        //?}
    }

    private long amount() {
        try {
            return Long.parseLong(amountField.getValue().trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private void send(int action, long amount) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(action);
        buf.writeVarLong(amount);
        NetClient.sendToServer(NotchPackets.LOAN_ACTION, buf);
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int keyCode = event.key(), scanCode = event.scancode(), modifiers = event.modifiers();
    *///?} else {
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    //?}
        if (NotchWidgets.typingInField(keyCode, scanCode, modifiers, amountField)) return true;
        //? if >=1.21.11 {
        /*return super.keyPressed(event);
        *///?} else {
        return super.keyPressed(keyCode, scanCode, modifiers);
        //?}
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
}
