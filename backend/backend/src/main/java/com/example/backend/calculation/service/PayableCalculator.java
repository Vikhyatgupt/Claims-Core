package com.example.backend.calculation.service;

import com.example.backend.calculation.dto.BillCategory;
import com.example.backend.calculation.dto.BillLine;
import com.example.backend.calculation.dto.CalculationResult;
import com.example.backend.calculation.dto.DeductionReason;
import com.example.backend.calculation.dto.LineResult;
import com.example.backend.calculation.dto.MemberTerms;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;


public class PayableCalculator {

    private static final int NORMAL_ROOM_PERCENT = 1;
    private static final int ICU_PERCENT = 2;

    
    private static final Set<BillCategory> ASSOCIATED = EnumSet.of(
            BillCategory.PROFESSIONAL_FEES, BillCategory.INVESTIGATIONS, BillCategory.OTHERS);

    public CalculationResult calculate(List<BillLine> lines, MemberTerms terms) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("At least one bill line is required");
        }
        if (terms == null) {
            throw new IllegalArgumentException("Member terms are required");
        }
        int n = lines.size();
        long[] admissible = new long[n];
        DeductionReason[] reasons = new DeductionReason[n];
        String[] notes = new String[n];
        Ratio lowest = null;

        
        for (int i = 0; i < n; i++) {
            BillLine line = lines.get(i);
            admissible[i] = line.billedPaise();
            reasons[i] = DeductionReason.NONE;
            notes[i] = "Payable in full";
            if (line.nonPayable()) {
                admissible[i] = 0;
                reasons[i] = DeductionReason.NON_PAYABLE;
                notes[i] = "On the non-payable list, deducted in full";
            } else if (line.category().isRoomRent()) {
                long limit = dailyLimit(line.category(), terms);
                if (line.ratePerDayPaise() > limit) {
                    admissible[i] = Math.multiplyExact(limit, (long) line.days());
                    reasons[i] = DeductionReason.ROOM_RENT_EXCESS;
                    notes[i] = "Daily rate " + rs(line.ratePerDayPaise()) + " is above the limit " + rs(limit)
                            + "; excess " + rs(line.ratePerDayPaise() - limit) + " x " + line.days()
                            + " days deducted";
                    Ratio ratio = new Ratio(limit, line.ratePerDayPaise());
                    if (lowest == null || ratio.lowerThan(lowest)) {
                        lowest = ratio;
                    }
                }
            }
        }

        
        if (lowest != null) {
            for (int i = 0; i < n; i++) {
                BillLine line = lines.get(i);
                if (reasons[i] == DeductionReason.NONE && ASSOCIATED.contains(line.category())) {
                    admissible[i] = RoundingRule.scaleByRatio(line.billedPaise(), lowest.limitPaise, lowest.ratePaise);
                    reasons[i] = DeductionReason.ROOM_RENT_PROPORTION;
                    notes[i] = "Reduced in proportion " + rs(lowest.limitPaise) + " / " + rs(lowest.ratePaise)
                            + " because room rent was above the limit";
                }
            }
        }

        // Step 3: totals, co-pay on the admissible total, then the cap by the sum insured balance.
        List<LineResult> results = new ArrayList<>(n);
        long billedTotal = 0;
        long admissibleTotal = 0;
        for (int i = 0; i < n; i++) {
            BillLine line = lines.get(i);
            results.add(new LineResult(line.description(), line.category(), line.billedPaise(),
                    line.billedPaise() - admissible[i], reasons[i], admissible[i], notes[i]));
            billedTotal = Math.addExact(billedTotal, line.billedPaise());
            admissibleTotal = Math.addExact(admissibleTotal, admissible[i]);
        }
        long coPay = RoundingRule.coPayToWholeRupee(admissibleTotal, terms.coPayPercent());
        long approved = admissibleTotal - coPay;
        boolean capped = approved > terms.balancePaise();
        long finalApproved = capped ? terms.balancePaise() : approved;

        return new CalculationResult(results, billedTotal, admissibleTotal,
                lowest == null ? null : rs(lowest.limitPaise) + " / " + rs(lowest.ratePaise),
                terms.coPayPercent(), coPay, approved, finalApproved, capped, billedTotal - finalApproved);
    }

    private static long dailyLimit(BillCategory category, MemberTerms terms) {
        if (terms.roomLimitPaise() != null) {
            return terms.roomLimitPaise();
        }
        int percent = category == BillCategory.ICU ? ICU_PERCENT : NORMAL_ROOM_PERCENT;
        return RoundingRule.percentOfToPaise(terms.sumInsuredPaise(), percent);
    }

    private static String rs(long paise) {
        return String.format(Locale.ENGLISH, "Rs. %,d.%02d", paise / 100, paise % 100);
    }

    private record Ratio(long limitPaise, long ratePaise) {
        boolean lowerThan(Ratio other) {
            return Math.multiplyExact(limitPaise, other.ratePaise) < Math.multiplyExact(other.limitPaise, ratePaise);
        }
    }
}