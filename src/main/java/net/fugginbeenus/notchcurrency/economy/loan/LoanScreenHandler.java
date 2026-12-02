package net.fugginbeenus.notchcurrency.economy.loan;

import net.fugginbeenus.notchcurrency.registry.ModScreenHandlers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LoanScreenHandler extends AbstractContainerMenu {

    public static final int P_ENABLED   = 0;
    public static final int P_DEBT      = 1;
    public static final int P_MAX       = 2;
    public static final int P_INTEREST  = 3;
    public static final int P_TERM      = 4;
    public static final int P_DAYS_LEFT = 5; // negative = overdue
    public static final int P_LENDER_HERE = 6;
    public static final int P_MEMBER    = 7;
    public static final int P_LENDABLE  = 8;
    public static final int P_REQUESTS  = 9;
    public static final int P_APP       = 10;
    public static final int APP_NONE = 0, APP_PENDING = 1, APP_APPROVED = 2, APP_OFFERED = 3;
    private static final int PROP_COUNT = 11;

    private final Inventory playerInv;
    private final Level world;
    private final String lenderId;
    private final LoanTerms terms;
    private final net.fugginbeenus.notchcurrency.core.WideData props = new net.fugginbeenus.notchcurrency.core.WideData(PROP_COUNT);

    public LoanScreenHandler(int containerId, Inventory inv) {
        this(containerId, inv, "");
    }

    public LoanScreenHandler(int containerId, Inventory inv, String lenderId) {
        this(containerId, inv, lenderId, null);
    }

    public LoanScreenHandler(int containerId, Inventory inv, String lenderId, LoanTerms terms) {
        super(ModScreenHandlers.LOAN, containerId);
        this.playerInv = inv;
        this.lenderId = lenderId == null ? "" : lenderId;
        this.terms = terms;
        this.world = inv.player.level();
        this.addDataSlots(props.halves());
        refresh();
    }

    public String lenderId() {
        return lenderId;
    }

    public LoanTerms terms() {
        return terms == null ? LoanTerms.server() : terms;
    }

    public int prop(int i) {
        return props.get(i);
    }

    private void refresh() {
        if (!(world instanceof ServerLevel)) return;
        if (!(playerInv.player instanceof ServerPlayer sp) || sp.level().getServer() == null) return;
        props.set(P_ENABLED, LoanManager.isEnabled() ? 1 : 0);
        props.set(P_DEBT, clamp(LoanState.get(sp.level().getServer()).getDebt(sp.getUUID())));
        LoanTerms t = terms();
        props.set(P_MAX, clamp(t.limit()));
        props.set(P_INTEREST, t.interest());
        props.set(P_TERM, t.days());
        props.set(P_REQUESTS, LoanManager.requestsOn() ? 1 : 0);
        props.set(P_APP, LoanApplications.stateFor(sp.level().getServer(), sp.getUUID()));
        props.set(P_DAYS_LEFT, LoanManager.daysLeft(sp.level().getServer(), sp.getUUID()));
        LoanState loans = LoanState.get(sp.level().getServer());
        props.set(P_LENDER_HERE, loans.getDebt(sp.getUUID()) <= 0
                || loans.lenderOf(sp.getUUID()).equals(lenderId) ? 1 : 0);
        net.fugginbeenus.notchcurrency.npc.faction.Faction lender = LoanManager.lender(sp.level().getServer(), lenderId);
        props.set(P_MEMBER, lender == null || net.fugginbeenus.notchcurrency.economy.FactionBank.isMember(sp, lender) ? 1 : 0);
        props.set(P_LENDABLE, lender == null ? -1
                : clamp(net.fugginbeenus.notchcurrency.economy.FactionBank.balance(sp.level().getServer(), lender)));
    }

    private static int clamp(long v) {
        return (int) Math.min(Integer.MAX_VALUE, Math.max(Integer.MIN_VALUE, v));
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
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
