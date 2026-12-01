package net.fugginbeenus.notchcurrency.shop;

import net.fugginbeenus.notchcurrency.compat.StackData;
import net.fugginbeenus.notchcurrency.registry.ModScreenHandlers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ShopBrowseScreenHandler extends AbstractContainerMenu {

    public static final int VIS_ROWS = 6, PER_PAGE = VIS_ROWS;

    public static final int P_PAGE = 0, P_TOTAL_PAGES = 1, P_COUNT = 2, P_STATUS = 3, P_SIGN = 4;
    public static final int STATUS_CLOSED = 0, STATUS_OPEN = 1, STATUS_RENT_PAUSED = 2;
    public static final int P_SORT = P_SIGN + SignStyles.SLOTS;
    public static final int SORT_SHOP = 0, SORT_LOW = 1, SORT_HIGH = 2, BUTTON_SORT = 2;
    private static final Map<UUID, Integer> SORT_BY_PLAYER = new HashMap<>();

    private final UUID shopId;
    private final String shopName;
    private final String greeting;
    @Nullable private final UUID npcId;
    @Nullable private final PlayerShop shop;
    private final SimpleContainer rowInv = new SimpleContainer(PER_PAGE);
    private final ContainerData props = new SimpleContainerData(P_SORT + 1);
    private int page = 0;
    private int sort = SORT_SHOP;

    private static final class ReadOnlySlot extends Slot {
        ReadOnlySlot(Container inv, int i, int x, int y) { super(inv, i, x, y); }
        @Override public boolean mayPlace(ItemStack s) { return false; }
        @Override public boolean mayPickup(Player p) { return false; }
    }

    static UUID readNpcId(FriendlyByteBuf buf) {
        return buf.readBoolean() ? buf.readUUID() : null;
    }

    public ShopBrowseScreenHandler(int containerId, Inventory inv, FriendlyByteBuf buf) {
        this(containerId, inv, buf.readUUID(), buf.readUtf(256), buf.readUtf(256), readNpcId(buf), null);
    }

    public ShopBrowseScreenHandler(int containerId, Inventory inv, UUID shopId, String shopName,
                                   String greeting, @Nullable UUID npcId, @Nullable PlayerShop shop) {
        super(ModScreenHandlers.SHOP_BROWSE, containerId);
        this.shopId = shopId;
        this.shopName = shopName;
        this.greeting = greeting;
        this.npcId = npcId;
        this.shop = shop;
        if (shop != null) sort = SORT_BY_PLAYER.getOrDefault(inv.player.getUUID(), SORT_SHOP);
        this.addDataSlots(props);
        for (int i = 0; i < PER_PAGE; i++) {
            this.addSlot(new ReadOnlySlot(rowInv, i, -10000, -10000));
        }
        final int invX = 43, invY = 158;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, invX + col * 18, invY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, invX + col * 18, invY + 58));
        }
        refresh();
    }

    public UUID shopId() { return shopId; }
    public String shopName() { return shopName; }
    public String greeting() { return greeting; }
    @Nullable public UUID npcId() { return npcId; }
    public ItemStack rowStack(int i) { return rowInv.getItem(i); }
    public int prop(int i) { return props.get(i); }

    private void refresh() {
        if (shop == null) return;
        props.set(P_STATUS, !shop.isOpen() ? STATUS_CLOSED
                : shop.isRentPaused() ? STATUS_RENT_PAUSED : STATUS_OPEN);
        SignStyles.write(props, P_SIGN, shop.getSign());

        List<ShopListing> listings = sorted(shop.getListings());
        props.set(P_SORT, sort);
        int totalPages = Math.max(1, (listings.size() + PER_PAGE - 1) / PER_PAGE);
        if (page >= totalPages) page = totalPages - 1;
        if (page < 0) page = 0;
        props.set(P_PAGE, page);
        props.set(P_TOTAL_PAGES, totalPages);
        props.set(P_COUNT, listings.size());

        int start = page * PER_PAGE;
        for (int i = 0; i < PER_PAGE; i++) {
            int idx = start + i;
            rowInv.setItem(i, idx < listings.size()
                    ? displayStack(listings.get(idx), shop != null && shop.isAdminMode()) : ItemStack.EMPTY);
        }
    }

    private List<ShopListing> sorted(List<ShopListing> all) {
        if (sort == SORT_SHOP) return all;
        List<ShopListing> out = new ArrayList<>(all);
        out.sort((a, b) -> {
            int pa = a.currentCoinPrice(), pb = b.currentCoinPrice();
            if ((pa > 0) != (pb > 0)) return pa > 0 ? -1 : 1;
            if (pa <= 0) return 0;
            return sort == SORT_LOW ? Integer.compare(pa, pb) : Integer.compare(pb, pa);
        });
        return out;
    }

    static ItemStack displayStack(ShopListing listing, boolean adminStock) {
        ItemStack carrier = listing.getItemForSale().copy();
        if (carrier.isEmpty()) return ItemStack.EMPTY;
        CompoundTag t = StackData.editData(carrier);
        net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(t, "nc_lid", listing.getId());
        t.putInt("nc_price", listing.currentCoinPrice());
        t.putString("nc_bname", listing.acceptsBarter() ? listing.getItemPrice().getHoverName().getString() : "");
        t.putInt("nc_bcount", listing.acceptsBarter() ? listing.getItemPriceCount() : 0);
        t.putInt("nc_stock", adminStock ? -1 : listing.getStockQuantitySafe());
        t.putInt("nc_pays", listing.currentShopPays());
        if (listing.acceptsBarter()) {
            ItemStack bs = listing.getItemPrice().copy();
            bs.setCount(Math.max(1, Math.min(64, listing.getItemPriceCount())));
            t.put("nc_bstack", StackData.writeStack(bs));
        }
        StackData.commitData(carrier, t);
        return carrier;
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer)) return false;
        if (id == 0) page = Math.max(0, page - 1);
        else if (id == 1) page = page + 1;
        else if (id == BUTTON_SORT) {
            sort = (sort + 1) % 3;
            page = 0;
            SORT_BY_PLAYER.put(player.getUUID(), sort);
        }
        else return false;
        refresh();
        broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
