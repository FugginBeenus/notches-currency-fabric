package net.fugginbeenus.notchcurrency.economy.loan;

import net.fugginbeenus.notchcurrency.compat.StateData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LoanState extends SavedData implements net.fugginbeenus.notchcurrency.compat.NbtState {

    private static final String DATA_KEY = "notchcurrency_loans";

    public static final class Loan {
        public long debt;
        public long dueTime;         // game time the loan must be repaid by
        public boolean lateFeeApplied;
        public String lender;
        public int interest = -1;
        public long ceiling = 0L;

        Loan(long debt, long dueTime, boolean lateFeeApplied, String lender) {
            this.debt = debt;
            this.dueTime = dueTime;
            this.lateFeeApplied = lateFeeApplied;
            this.lender = lender == null ? "" : lender;
        }
    }

    public static final class Application {
        public final UUID id;
        public final UUID applicant;
        public final String applicantName;
        public String lender;
        public final long amount;
        public final int days;
        public final int interest;
        public final String note;
        public final long created;
        public String status;
        public long decidedAt;
        public String reply = "";
        public String decidedBy = "";
        public boolean held;
        public String outKind = "";
        @Nullable public UUID outTo;
        @Nullable public UUID banker;
        public long offerAmount;
        public int offerDays;
        public int offerInterest;

        public Application(UUID id, UUID applicant, String applicantName, String lender, long amount, int days,
                           int interest, String note, long created, String status) {
            this.id = id;
            this.applicant = applicant;
            this.applicantName = applicantName;
            this.lender = lender == null ? "" : lender;
            this.amount = amount;
            this.days = days;
            this.interest = interest;
            this.note = note == null ? "" : note;
            this.created = created;
            this.status = status;
        }

        public boolean offered() {
            return offerAmount > 0;
        }

        public long payAmount() {
            return offered() ? offerAmount : amount;
        }

        public int payDays() {
            return offered() ? offerDays : days;
        }

        public int payInterest() {
            return offered() ? offerInterest : interest;
        }
    }

    private final Map<UUID, Loan> loans = new HashMap<>();
    private final Map<UUID, Application> apps = new java.util.LinkedHashMap<>();

    public static LoanState get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        DimensionDataStorage mgr = overworld.getDataStorage();
        return StateData.getOrCreate(mgr, LoanState::new, LoanState::fromNbt, DATA_KEY);
    }

    @Nullable
    public Loan get(UUID player) {
        return loans.get(player);
    }

    public long getDebt(UUID player) {
        Loan l = loans.get(player);
        return l == null ? 0L : l.debt;
    }

    public String lenderOf(UUID player) {
        Loan l = loans.get(player);
        return l == null || l.debt <= 0 ? "" : l.lender;
    }

    public void borrow(UUID player, long amount, long dueTime, String lender) {
        Loan l = loans.get(player);
        if (l == null) {
            loans.put(player, new Loan(amount, dueTime, false, lender));
        } else {
            l.debt += amount;
        }
        setDirty();
    }

    public void borrow(UUID player, long amount, long dueTime, String lender, int interest, long ceiling) {
        Loan l = loans.get(player);
        if (l == null) {
            l = new Loan(amount, dueTime, false, lender);
            l.interest = interest;
            l.ceiling = ceiling;
            loans.put(player, l);
        } else {
            l.debt += amount;
            l.ceiling = Math.max(l.ceiling, ceiling);
        }
        setDirty();
    }

    public java.util.Collection<Application> apps() {
        return apps.values();
    }

    @Nullable
    public Application app(UUID id) {
        return apps.get(id);
    }

    public void removeApps(java.util.Collection<UUID> ids) {
        for (UUID id : ids) apps.remove(id);
        setDirty();
    }

    public void addApp(Application app) {
        apps.put(app.id, app);
        setDirty();
    }

    public void setDebt(UUID player, long debt) {
        Loan l = loans.get(player);
        if (l == null) return;
        if (debt <= 0) loans.remove(player);
        else l.debt = debt;
        setDirty();
    }

    public void markDirtyPublic() {
        setDirty();
    }

    public void moveLender(String from, String to) {
        for (Loan l : loans.values()) {
            if (from.equals(l.lender)) l.lender = to == null ? "" : to;
        }
        setDirty();
    }

    public Map<UUID, Loan> snapshot() {
        return new HashMap<>(loans);
    }

    //? if >=1.21.11 {
    /*
    *///?} elif >=1.21 {
    /*@Override
    public CompoundTag save(CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        return writeNbt(nbt);
    }
    *///?} else {
    @Override
    public CompoundTag save(CompoundTag nbt) {
        return writeNbt(nbt);
    }
    //?}

    @Override
    public CompoundTag writeNbt(CompoundTag nbt) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Loan> e : loans.entrySet()) {
            CompoundTag o = new CompoundTag();
            net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(o, "Player", e.getKey());
            o.putLong("Debt", e.getValue().debt);
            o.putLong("Due", e.getValue().dueTime);
            o.putBoolean("Late", e.getValue().lateFeeApplied);
            if (!e.getValue().lender.isEmpty()) o.putString("Lender", e.getValue().lender);
            if (e.getValue().interest >= 0) o.putInt("Interest", e.getValue().interest);
            if (e.getValue().ceiling > 0) o.putLong("Ceiling", e.getValue().ceiling);
            list.add(o);
        }
        nbt.put("Loans", list);
        ListTag appList = new ListTag();
        for (Application a : apps.values()) {
            CompoundTag o = new CompoundTag();
            net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(o, "Id", a.id);
            net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(o, "Applicant", a.applicant);
            o.putString("Name", a.applicantName);
            o.putString("Lender", a.lender);
            o.putLong("Amount", a.amount);
            o.putInt("Days", a.days);
            o.putInt("Interest", a.interest);
            o.putString("Note", a.note);
            o.putLong("Created", a.created);
            o.putString("Status", a.status);
            o.putLong("Decided", a.decidedAt);
            o.putString("Reply", a.reply);
            o.putString("By", a.decidedBy);
            o.putBoolean("Held", a.held);
            o.putString("OutKind", a.outKind);
            if (a.outTo != null) net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(o, "OutTo", a.outTo);
            if (a.banker != null) net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(o, "Banker", a.banker);
            if (a.offered()) {
                o.putLong("OfferAmount", a.offerAmount);
                o.putInt("OfferDays", a.offerDays);
                o.putInt("OfferInterest", a.offerInterest);
            }
            appList.add(o);
        }
        nbt.put("Apps", appList);
        return nbt;
    }

    public static LoanState fromNbt(CompoundTag nbt) {
        LoanState state = new LoanState();
        ListTag list = nbt.getList("Loans", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag o = list.getCompound(i);
            try {
                long debt = o.getLong("Debt");
                if (debt > 0) {
                    Loan l = new Loan(debt, o.getLong("Due"), o.getBoolean("Late"), o.getString("Lender"));
                    l.interest = o.contains("Interest") ? o.getInt("Interest") : -1;
                    l.ceiling = o.contains("Ceiling") ? o.getLong("Ceiling") : 0L;
                    state.loans.put(net.fugginbeenus.notchcurrency.compat.Nbt.getUuid(o, "Player"), l);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
        ListTag appList = nbt.getList("Apps", Tag.TAG_COMPOUND);
        for (int i = 0; i < appList.size(); i++) {
            CompoundTag o = appList.getCompound(i);
            try {
                Application a = new Application(net.fugginbeenus.notchcurrency.compat.Nbt.getUuid(o, "Id"),
                        net.fugginbeenus.notchcurrency.compat.Nbt.getUuid(o, "Applicant"), o.getString("Name"),
                        o.getString("Lender"), o.getLong("Amount"), o.getInt("Days"), o.getInt("Interest"),
                        o.getString("Note"), o.getLong("Created"), o.getString("Status"));
                a.decidedAt = o.getLong("Decided");
                a.reply = o.getString("Reply");
                a.decidedBy = o.getString("By");
                a.held = o.getBoolean("Held");
                a.outKind = o.getString("OutKind");
                if (o.contains("OutTo")) a.outTo = net.fugginbeenus.notchcurrency.compat.Nbt.getUuid(o, "OutTo");
                if (o.contains("Banker")) a.banker = net.fugginbeenus.notchcurrency.compat.Nbt.getUuid(o, "Banker");
                if (o.contains("OfferAmount")) {
                    a.offerAmount = o.getLong("OfferAmount");
                    a.offerDays = o.getInt("OfferDays");
                    a.offerInterest = o.getInt("OfferInterest");
                }
                state.apps.put(a.id, a);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return state;
    }
}
