package com.parkinglot.util;

public final class InputValidator {

    private InputValidator() {

    }

    public static boolean isValidRegistrationNumber(String registrationNumber) {
        if (registrationNumber == null) {
            return false;
        }
        String trimmed = registrationNumber.trim();
        return !trimmed.isEmpty() && !trimmed.contains(" ");
    }

    public static String normalizeRegistrationNumber(String registrationNumber) {
        return registrationNumber.trim().toUpperCase();
    }

    public static int parseMenuChoice(String rawInput) {
        try {
            return Integer.parseInt(rawInput.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
