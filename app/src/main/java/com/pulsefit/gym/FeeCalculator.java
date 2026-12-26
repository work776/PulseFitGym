package com.pulsefit.gym;

import java.util.Locale;

public final class FeeCalculator {

    static final long TRAINER = 20_000;
    static final long LOCKER = 3_000;

    private FeeCalculator() { }

    public static long monthlyFee(String plan) {
        switch (plan) {
            case "Basic":    return 15_000;
            case "Standard": return 25_000;
            case "Premium":  return 40_000;
            default: throw new IllegalArgumentException("Unknown plan: " + plan);
        }
    }

    public static int discountPercent(int months) {
        if (months >= 12) return 15;
        if (months >= 6) return 10;
        if (months >= 3) return 5;
        return 0;
    }

    public static long subtotal(String plan, int months, boolean trainer, boolean locker) {
        if (months < 1 || months > 24) {
            throw new IllegalArgumentException("Months must be from 1 to 24");
        }
        long perMonth = monthlyFee(plan) + (trainer ? TRAINER : 0) + (locker ? LOCKER : 0);
        return perMonth * months;
    }

    public static long total(String plan, int months, boolean trainer, boolean locker) {
        long subtotal = subtotal(plan, months, trainer, locker);
        return subtotal - subtotal * discountPercent(months) / 100;
    }

    public static String format(long baisa) {
        return String.format(Locale.US, "OMR %d.%03d", baisa / 1000, baisa % 1000);
    }
}
