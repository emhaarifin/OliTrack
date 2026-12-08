package com.example.olitrack;

import java.text.NumberFormat;
import java.util.Locale;

public class OilCalculator {
    public static final int WARNING_LIMIT_KM = 500;

    public static final String STATUS_SAFE = "Aman";
    public static final String STATUS_SOON = "Segera ganti oli";
    public static final String STATUS_DUE = "Sudah waktunya ganti oli";

    public static final int INPUT_VALID = 0;
    public static final int INPUT_EMPTY = 1;
    public static final int INPUT_NOT_NUMBER = 2;
    public static final int INPUT_NOT_POSITIVE = 3;

    public int calculateRemainingKm(int intervalKm, int totalKm, int lastOilChangeKm) {
        int kmSinceOilChange = totalKm - lastOilChangeKm;
        return intervalKm - kmSinceOilChange;
    }

    public int calculateNextOilChangeKm(int intervalKm, int lastOilChangeKm) {
        return lastOilChangeKm + intervalKm;
    }

    public String getOilStatus(int remainingKm) {
        if (remainingKm > WARNING_LIMIT_KM) {
            return STATUS_SAFE;
        } else if (remainingKm > 0) {
            return STATUS_SOON;
        } else {
            return STATUS_DUE;
        }
    }

    public int validateKmInput(String text) {
        if (text == null || text.trim().isEmpty()) {
            return INPUT_EMPTY;
        }
        int value;
        try {
            value = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return INPUT_NOT_NUMBER;
        }
        if (value <= 0) {
            return INPUT_NOT_POSITIVE;
        }
        return INPUT_VALID;
    }

    public static String formatKm(int km) {
        NumberFormat format = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));
        return format.format(km) + " km";
    }
}
