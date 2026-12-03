package net.fugginbeenus.notchcurrency.economy.loan;

import net.fugginbeenus.notchcurrency.entity.NotchNpcEntity;
import org.jetbrains.annotations.Nullable;

public record LoanTerms(long limit, int days, int interest) {

    public static final long MAX_LIMIT = 1_000_000_000L;
    public static final int MAX_DAYS = 365;

    public static LoanTerms server() {
        return new LoanTerms(LoanManager.getMaxDebt(), LoanManager.getTermDays(), LoanManager.getInterestPercent());
    }

    public static boolean live(NotchNpcEntity npc) {
        return npc.loanTermsByAdmin() || net.fugginbeenus.notchcurrency.economy.NpcBank.of(npc) != null;
    }

    public static LoanTerms of(@Nullable NotchNpcEntity npc) {
        LoanTerms s = server();
        if (npc == null || !live(npc)) return s;
        return new LoanTerms(
                npc.getLoanLimit() >= 0 ? npc.getLoanLimit() : s.limit,
                npc.getLoanDays() > 0 ? npc.getLoanDays() : s.days,
                npc.getLoanInterest() >= 0 ? npc.getLoanInterest() : s.interest);
    }

    public static long ceilingFor(long principal) {
        int m = LoanManager.ceilingMultiplier();
        if (m <= 0) return Long.MAX_VALUE;
        return principal > Long.MAX_VALUE / m ? Long.MAX_VALUE : principal * m;
    }
}
