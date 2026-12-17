package dz.ba.portail.util;

import java.time.LocalDate;

public final class AlcDateUtils {
    private AlcDateUtils() {}

    /**
     * Extrait de AlcService — utiliser aussi depuis RemboursementALCService.
     * Pour le remboursement : passer dateOctroiChange à la place de dateAllez.
     */
    public static int computeAnneeAllocation(LocalDate date, String alcStartDateStr) {
        if (date == null || alcStartDateStr == null || alcStartDateStr.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "computeAnneeAllocation: date et alcStartDateStr sont requis");
        }
        LocalDate base = LocalDate.parse(alcStartDateStr.trim());
        LocalDate start = base;
        // Si date avant la base, recule jusqu'à trouver la période
        if (date.isBefore(start)) {
            while (date.isBefore(start)) {
                start = start.minusYears(1);
            }
        } else {
            // Avance tant que date >= start + 1 an
            while (!date.isBefore(start.plusYears(1))) {
                start = start.plusYears(1);
            }
        }
        return start.getYear();
    }

    /** Même logique que computeActiveAllocationPeriod dans AlcService. */
    public static LocalDate[] computeActiveAllocationPeriod(LocalDate base, LocalDate today) {
        LocalDate start = base;
        while (!today.isBefore(start.plusYears(1))) {
            start = start.plusYears(1);
        }
        return new LocalDate[]{start, start.plusYears(1)};
    }
}
