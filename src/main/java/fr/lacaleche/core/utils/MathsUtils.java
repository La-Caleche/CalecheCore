package fr.lacaleche.core.utils;

public class MathsUtils {

    public static int parseInt(String value) {
        return parseInt(value, 0);
    }

    public static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    public static boolean isNumeric(String value) {
        if (value == null) {
            return false;
        }
        try {
            double d = Double.parseDouble(value);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }

    public static boolean isDouble(String string) {
        if (!string.matches("(-?)([0-9]*)\\.([0-9]+)") || matchString(string)) return false;
        return isNumeric(string);
    }

    public static boolean isInt(String string) {
        if (!string.matches("(-?)([0-9]*)") || string.matches("\\.+") || matchString(string)) return false;
        return isNumeric(string);
    }

    public static boolean matchString(String string) {
        return string.matches("[A-z]+");
    }

}
