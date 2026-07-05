package util;

import exception.InvalidAgeException;
import java.util.regex.Pattern;

/**
 * Centralized field validation used across the application.
 */
public class Validation {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$"); // 10 digit mobile

    private Validation() {
    }

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static void validateAge(int age) throws InvalidAgeException {
        if (age <= 0 || age > 130) {
            throw new InvalidAgeException("Invalid age: " + age + ". Age must be between 1 and 130.");
        }
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidName(String name) {
        return !isEmpty(name) && name.matches("^[a-zA-Z .]+$");
    }

    public static boolean isPositive(double value) {
        return value >= 0;
    }
}
