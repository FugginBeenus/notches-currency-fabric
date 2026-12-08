package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.core.NotchCurrency;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.fugginbeenus.notchcurrency.shop.ShopListingEditScreenHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class ShopListingEditScreen extends AbstractContainerScreen<ShopListingEditScreenHandler> implements net.fugginbeenus.notchcurrency.compat.GuiScale.Tall {

    private static final int W = 210, H = 296;

    private EditBox priceField;
    private EditBox paysField;
    private EditBox refillField;
    private EditBox limitField;

    public ShopListingEditScreen(ShopListingEditScreenHandler handler, Inventory inv, Component title) {
        //? if >=26.1 {
        /*super(handler, inv, title, W, H);
        *///?} else {
        super(handler, inv, title);
        this.imageWidth = W;
        this.imageHeight = H;
        //?}
        this.titleLabelX = -1000;
        this.inventoryLabelX = -1000;
    }

    @Override
    protected void init() {
        super.init();
        String old = priceField == null
                ? (menu.priceProp() > 0 ? String.valueOf(menu.priceProp()) : "")
                : priceField.getValue();
        priceField = new EditBox(this.font, this.leftPos + 62, this.topPos + 53, 41, 10, Component.literal("Price"));
        priceField.setMaxLength(7);
        priceField.setBordered(false);
        priceField.setTextColor(NotchWidgets.COIN_GOLD);
        priceField.setHint(Component.literal("0").withStyle(ChatFormatting.DARK_GRAY));
        net.fugginbeenus.notchcurrency.compat.Render.setFilter(priceField, s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        priceField.setValue(old);
        addRenderableWidget(priceField);

        String oldPays = paysField == null
                ? (menu.paysProp() > 0 ? String.valueOf(menu.paysProp()) : "")
                : paysField.getValue();
        paysField = numberBox(this.leftPos + 164, this.topPos + 53, 31, "0", oldPays);
        paysField.setMaxLength(7);
        paysField.setTextColor(NotchWidgets.COIN_GOLD);
        addRenderableWidget(paysField);

        String oldRefill = refillField == null
                ? (menu.restockToProp() > 0 ? String.valueOf(menu.restockToProp()) : "")
                : refillField.getValue();
        refillField = numberBox(this.leftPos + 62, this.topPos + 178, 30, "0", oldRefill);
        addRenderableWidget(refillField);

        String oldLimit = limitField == null
                ? (menu.limitProp() > 0 ? String.valueOf(menu.limitProp()) : "")
                : limitField.getValue();
        limitField = numberBox(this.leftPos + 162, this.topPos + 178, 32, "off", oldLimit);
        addRenderableWidget(limitField);

        boolean editing = menu.hasListing();
        refillField.setVisible(editing);
        limitField.setVisible(editing);
    }

    private EditBox numberBox(int x, int y, int w, String hint, String value) {
        EditBox box = new EditBox(this.font, x, y, w, 10, Component.literal(hint));
        box.setMaxLength(4);
        box.setBordered(false);
        box.setHint(Component.literal(hint).withStyle(ChatFormatting.DARK_GRAY));
        net.fugginbeenus.notchcurrency.compat.Render.setFilter(box, t -> t.isEmpty() || t.chars().allMatch(Character::isDigit));
        box.setValue(value);
        return box;
    }

    private int numberIn(EditBox box) {
        try {
            return box.getValue().isEmpty() ? 0 : Integer.parseInt(box.getValue());
        } catch (NumberFormatException bad) {
            return 0;
        }
    }

    private int price() {
        try {
            return priceField.getValue().isEmpty() ? 0 : Integer.parseInt(priceField.getValue());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String fit(String s, int max) {
        while (s.length() > 3 && this.font.width(s) > max) s = s.substring(0, s.length() - 2) + "…";
        return s;
    }

    //? if >=26.1 {
    /*@Override
    public void extractContents(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    protected void renderBg(GuiGraphics ctx, float delta, int mouseX, int mouseY) {
    //?}
        final int x = this.leftPos, y = this.topPos;
        boolean editing = menu.hasListing();
        NotchWidgets.panel(ctx, x, y, W, H);
        NotchWidgets.title(ctx, this.font, editing ? "Edit Listing" : "New Listing", x + W / 2, y + 8, NotchWidgets.Plate.STEEL);
        NotchWidgets.slot(ctx, x + ShopListingEditScreenHandler.SALE_X - 1, y + ShopListingEditScreenHandler.SALE_Y - 1);
        ItemStack sale = menu.saleSample();
        if (sale.isEmpty()) {
            String hint = editing && !menu.currentSaleDesc().isEmpty()
                    ? "Selling: " + menu.currentSaleDesc() : "Drop what you sell here";
            ctx.drawString(this.font, fit(hint, 156), x + 34, y + 25, NotchTheme.TEXT_MUTED, false);
            ctx.drawString(this.font, editing ? "(empty = keep item)" : "(count = per sale)",
                    x + 34, y + 35, NotchTheme.TEXT_MUTED, false);
        } else {
            ctx.drawString(this.font, "Each sale gives " + sale.getCount(), x + 34, y + 25, NotchTheme.TEXT_DARK, false);
            ctx.drawString(this.font, "(returns on close)", x + 34, y + 35, NotchTheme.TEXT_MUTED, false);
        }
        ctx.drawString(this.font, "Price", x + 12, y + 53, NotchTheme.TEXT_DARK, false);
        NotchWidgets.coinInput(ctx, x + 44, y + 48, 62);
        ctx.drawString(this.font, "Pays", x + 116, y + 53, NotchTheme.TEXT_DARK, false);
        NotchWidgets.coinInput(ctx, x + 146, y + 48, 52);

        NotchWidgets.slot(ctx, x + ShopListingEditScreenHandler.BARTER_X - 1, y + ShopListingEditScreenHandler.BARTER_Y - 1);
        ItemStack barter = menu.barterSample();
        if (barter.isEmpty()) {
            String hint = editing && !menu.currentBarterDesc().isEmpty()
                    ? "Barter: " + menu.currentBarterDesc() : "Barter item";
            ctx.drawString(this.font, fit(hint, 108), x + 34, y + 73, NotchTheme.TEXT_MUTED, false);
            ctx.drawString(this.font, "(optional)", x + 34, y + 83, NotchTheme.TEXT_MUTED, false);
        } else {
            ctx.drawString(this.font, "Costs " + barter.getCount() + "× this", x + 34, y + 73, NotchTheme.TEXT_DARK, false);
            ctx.drawString(this.font, "(returns on close)", x + 34, y + 83, NotchTheme.TEXT_MUTED, false);
        }
        if (editing && !menu.currentBarterDesc().isEmpty()) {
            NotchWidgets.dangerButton(ctx, this.font, x + 150, y + 73, 48, 14, "Clear",
                    over(mouseX, mouseY, x + 150, y + 73, 48, 14));
        }

        int p = price();
        String barterText = !barter.isEmpty() ? barter.getCount() + "× " + barter.getHoverName().getString()
                : editing ? menu.currentBarterDesc() : "";
        MutableComponent line = Component.literal("Buyer pays: ");
        if (p > 0) line.append(NotchCurrency.coins(p));
        if (!barterText.isEmpty()) {
            if (p > 0) line.append(Component.literal(" + "));
            line.append(Component.literal(fit(barterText, 186 - this.font.width(line))));
        }
        boolean anyPrice = p > 0 || !barterText.isEmpty();
        Component summary = anyPrice ? line
                : menu.paysProp() > 0 ? Component.literal("You buy this one, you don't sell it.")
                : Component.literal("Set a Price to sell, or Pays to buy.");
        ctx.drawString(this.font, summary, x + 12, y + 96, anyPrice ? NotchTheme.TEXT_DARK : NotchTheme.TEXT_MUTED, false);

        NotchWidgets.slot(ctx, x + ShopListingEditScreenHandler.STOCK_X - 1, y + ShopListingEditScreenHandler.STOCK_Y - 1);
        ctx.drawString(this.font, "Stock: " + menu.stockProp(), x + 34, y + 112, NotchTheme.TEXT_DARK, false);
        if (editing) {
            ctx.drawString(this.font, "drop stacks here", x + 34, y + 122, NotchTheme.TEXT_MUTED, false);
            boolean canTake = menu.stockProp() > 0;
            NotchWidgets.neutralButton(ctx, this.font, x + 150, y + 111, 48, 14, "Take",
                    canTake && over(mouseX, mouseY, x + 150, y + 111, 48, 14));
        } else {
            ctx.drawString(this.font, "press Create to add stock", x + 34, y + 122, NotchTheme.TEXT_MUTED, false);
        }

        NotchWidgets.primaryButton(ctx, this.font, x + 12, y + 134, 70, 16,
                editing ? "Save" : "Create", over(mouseX, mouseY, x + 12, y + 134, 70, 16));
        if (editing) {
            NotchWidgets.dangerButton(ctx, this.font, x + 86, y + 134, 50, 16, "Delete",
                    over(mouseX, mouseY, x + 86, y + 134, 50, 16));
        }
        NotchWidgets.neutralButton(ctx, this.font, x + 150, y + 134, 48, 16, "Back",
                over(mouseX, mouseY, x + 150, y + 134, 48, 16));

        NotchWidgets.divider(ctx, x + 8, y + 153, W - 16);

        refillField.setVisible(editing);
        limitField.setVisible(editing);
        if (editing) {
            ctx.drawString(this.font, "Restock", x + 12, y + 161, NotchTheme.TEXT_DARK, false);
            NotchWidgets.neutralButton(ctx, this.font, x + 62, y + 158, 136, 14,
                    menu.restockModeProp().label(), over(mouseX, mouseY, x + 62, y + 158, 136, 14));

            ctx.drawString(this.font, "Refill to", x + 12, y + 178, NotchTheme.TEXT_DARK, false);
            NotchWidgets.inset(ctx, x + 58, y + 175, 38, 14, NotchTheme.DEEP);
            ctx.drawString(this.font, "Max each", x + 106, y + 178, NotchTheme.TEXT_DARK, false);
            NotchWidgets.inset(ctx, x + 158, y + 175, 40, 14, NotchTheme.DEEP);

            boolean dyn = menu.dynamicProp();
            boolean dynHover = over(mouseX, mouseY, x + 12, y + 192, 186, 14);
            if (dyn) {
                NotchWidgets.goldButton(ctx, this.font, x + 12, y + 192, 186, 14, "Prices follow demand", dynHover);
            } else {
                NotchWidgets.neutralButton(ctx, this.font, x + 12, y + 192, 186, 14, "Fixed prices", dynHover);
            }
        } else {
            NotchWidgets.centerText(ctx, this.font, "Press Create first.", x + W / 2, y + 172, NotchTheme.TEXT_DARK, false);
            NotchWidgets.centerText(ctx, this.font, "Then you can set restock and limits.", x + W / 2, y + 184,
                    NotchTheme.TEXT_MUTED, false);
        }

        NotchWidgets.divider(ctx, x + 8, y + 209, W - 16);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                NotchWidgets.slot(ctx, x + ShopListingEditScreenHandler.INV_X + col * 18 - 1,
                        y + ShopListingEditScreenHandler.INV_Y + row * 18 - 1);
            }
        }
        for (int col = 0; col < 9; col++) {
            NotchWidgets.slot(ctx, x + ShopListingEditScreenHandler.INV_X + col * 18 - 1,
                    y + ShopListingEditScreenHandler.HOTBAR_Y - 1);
        }
        //? if >=26.1 {
        /*
        super.extractContents(ctx, mouseX, mouseY, delta);
        *///?}
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        //? if <1.21 {
        this.renderBackground(ctx);
        //?}
        //? if >=26.1 {
        /*super.extractRenderState(ctx, mouseX, mouseY, delta);
        *///?} else {
        super.render(ctx, mouseX, mouseY, delta);
        //?}
        this.renderTooltip(ctx, mouseX, mouseY);
        if (menu.stockSample().isEmpty()
                && over(mouseX, mouseY, leftPos + ShopListingEditScreenHandler.STOCK_X, topPos + ShopListingEditScreenHandler.STOCK_Y, 16, 16)) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.literal("Stock bin"));
            if (menu.hasListing()) {
                lines.add(Component.literal("Drop stacks of the item you're").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("selling here to add stock.").withStyle(ChatFormatting.GRAY));
            } else {
                lines.add(Component.literal("Press Create first.").withStyle(ChatFormatting.GRAY));
            }
            ctx.renderComponentTooltip(this.font, lines, mouseX, mouseY);
        }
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
            boolean editing = menu.hasListing();
            if (over(mx, my, leftPos + 12, topPos + 134, 70, 16)) {
                NotchWidgets.click();
                NotchPacketsClient.sendShopEditAction(ShopListingEditScreenHandler.ACTION_SAVE, price());
                if (menu.hasListing()) {
                    NotchPacketsClient.sendShopEditAction(
                            ShopListingEditScreenHandler.ACTION_SET_RESTOCK_TO, numberIn(refillField));
                    NotchPacketsClient.sendShopEditAction(
                            ShopListingEditScreenHandler.ACTION_SET_LIMIT, numberIn(limitField));
                }
                NotchPacketsClient.sendShopEditAction(
                        ShopListingEditScreenHandler.ACTION_SET_PAYS, numberIn(paysField));
                return true;
            }
            if (editing && over(mx, my, leftPos + 86, topPos + 134, 50, 16)) {
                NotchWidgets.click();
                NotchPacketsClient.sendShopEditAction(ShopListingEditScreenHandler.ACTION_DELETE, 0);
                return true;
            }
            if (over(mx, my, leftPos + 150, topPos + 134, 48, 16)) {
                NotchWidgets.click();
                NotchPacketsClient.sendShopEditAction(ShopListingEditScreenHandler.ACTION_BACK, 0);
                return true;
            }
            if (editing && menu.stockProp() > 0 && over(mx, my, leftPos + 150, topPos + 111, 48, 14)) {
                NotchWidgets.click();
                NotchPacketsClient.sendShopEditAction(ShopListingEditScreenHandler.ACTION_RETURN_STOCK, 0);
                return true;
            }
            if (editing && !menu.currentBarterDesc().isEmpty() && over(mx, my, leftPos + 150, topPos + 73, 48, 14)) {
                NotchWidgets.click();
                NotchPacketsClient.sendShopEditAction(ShopListingEditScreenHandler.ACTION_CLEAR_BARTER, 0);
                return true;
            }
            if (editing && over(mx, my, leftPos + 62, topPos + 158, 136, 14)) {
                NotchWidgets.click();
                NotchPacketsClient.sendShopEditAction(ShopListingEditScreenHandler.ACTION_CYCLE_RESTOCK, 0);
                return true;
            }
            if (editing && over(mx, my, leftPos + 12, topPos + 192, 186, 14)) {
                NotchWidgets.click();
                NotchPacketsClient.sendShopEditAction(ShopListingEditScreenHandler.ACTION_TOGGLE_DYNAMIC, 0);
                return true;
            }
        }
        //? if >=1.21.11 {
        /*return super.mouseClicked(event, doubleClick);
        *///?} else {
        return super.mouseClicked(mouseX, mouseY, button);
        //?}
    }

    private boolean over(int mx, int my, int bx, int by, int bw, int bh) {
        return mx >= bx && mx < bx + bw && my >= by && my < by + bh;
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int keyCode = event.key(), scanCode = event.scancode(), modifiers = event.modifiers();
    *///?} else {
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    //?}
        if (NotchWidgets.typingInField(keyCode, scanCode, modifiers, priceField)) return true;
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

    @Override
    public int guiHeight() {
        return H + 12;
    }
}
