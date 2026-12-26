package com.pulsefit.gym;

public final class Validator {

    private Validator() { }

    public static String name(String value) {
        if (value.isEmpty()) return "Enter a name";
        return value.matches("[\\p{L}][\\p{L} .'-]{2,49}")
                ? null : "Use 3 to 50 letters";
    }

    public static String phone(String value) {
        if (value.isEmpty()) return "Enter a phone number";
        return value.matches("[279]\\d{7}")
                ? null : "Enter 8 digits starting with 2, 7 or 9";
    }

    public static String email(String value) {
        if (value.isEmpty()) return "Enter an email address";
        return value.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}")
                ? null : "Enter a valid email address";
    }

    public static String password(String value) {
        if (value.isEmpty()) return "Enter a password";
        return value.length() >= 8 && value.matches(".*[A-Za-z].*") && value.matches(".*\\d.*")
                ? null : "Use at least 8 characters, with a letter and a number";
    }

    public static String confirm(String password, String confirm) {
        return password.equals(confirm) ? null : "Passwords do not match";
    }

    public static String memberId(String value) {
        if (value.isEmpty()) return "Enter a member ID";
        return value.matches("GYM\\d{4}") ? null : "Use GYM and 4 digits, e.g. GYM0001";
    }

    public static String startDate(String value) {
        return value.isEmpty() ? "Choose a start date" : null;
    }

    public static String months(String value) {
        if (value.isEmpty()) return "Enter the number of months";
        if (!value.matches("\\d{1,2}")) return "Enter a whole number";
        int months = Integer.parseInt(value);
        return months >= 1 && months <= 24 ? null : "Enter a number from 1 to 24";
    }
}
