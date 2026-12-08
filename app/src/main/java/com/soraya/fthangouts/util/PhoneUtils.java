package com.soraya.fthangouts.util;

/**
 * Ayudas para comparar números de teléfono escritos de formas distintas.
 */
public final class PhoneUtils {

    // Un número español tiene 9 cifras; con eso se ignora el prefijo +34
    private static final int SIGNIFICANT_DIGITS = 9;

    private PhoneUtils() {
    }

    public static String digitsOnly(String phone) {
        if (phone == null) {
            return "";
        }
        StringBuilder digits = new StringBuilder();
        for (char c : phone.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.append(c);
            }
        }
        return digits.toString();
    }

    public static boolean isSameNumber(String first, String second) {
        String a = digitsOnly(first);
        String b = digitsOnly(second);
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }
        if (a.length() >= SIGNIFICANT_DIGITS && b.length() >= SIGNIFICANT_DIGITS) {
            return lastDigits(a).equals(lastDigits(b));
        }
        return a.equals(b);
    }

    private static String lastDigits(String digits) {
        return digits.substring(digits.length() - SIGNIFICANT_DIGITS);
    }
}
