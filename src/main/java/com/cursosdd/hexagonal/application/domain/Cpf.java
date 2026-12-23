package com.cursosdd.hexagonal.application.domain;

import com.cursosdd.hexagonal.application.domain.exception.InvalidCpfException;

public final class Cpf {

    private static final int LENGTH = 11;

    private final String value;

    private Cpf(String value) {
        this.value = value;
    }

    public static Cpf of(String raw) {
        if (raw == null) {
            throw new InvalidCpfException();
        }
        String digits = raw.replaceAll("[.\\-]", "");
        if (!digits.matches("\\d{" + LENGTH + "}") || allDigitsEqual(digits) || !hasValidCheckDigits(digits)) {
            throw new InvalidCpfException();
        }
        return new Cpf(digits);
    }

    public String value() {
        return value;
    }

    public String masked() {
        return "***." + value.substring(3, 6) + "." + value.substring(6, 9) + "-**";
    }

    private static boolean allDigitsEqual(String digits) {
        return digits.chars().distinct().count() == 1;
    }

    private static boolean hasValidCheckDigits(String digits) {
        int first = checkDigit(digits, 9);
        int second = checkDigit(digits, 10);
        return first == Character.getNumericValue(digits.charAt(9))
                && second == Character.getNumericValue(digits.charAt(10));
    }

    private static int checkDigit(String digits, int length) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += Character.getNumericValue(digits.charAt(i)) * (length + 1 - i);
        }
        int remainder = (sum * 10) % 11;
        return remainder == 10 ? 0 : remainder;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Cpf cpf && value.equals(cpf.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return masked();
    }
}
