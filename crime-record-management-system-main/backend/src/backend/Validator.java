package backend;

/**
 * Input validation utility for form fields.
 */
public class Validator {

    /**
     * Validate FIR number format: FIR-YYYY-NNN
     */
    public static boolean isValidFIR(String fir) {
        if (fir == null || fir.trim().isEmpty()) return false;
        return fir.matches("FIR-\\d{4}-\\d{3}");
    }

    /**
     * Validate date format: YYYY-MM-DD
     */
    public static boolean isValidDate(String date) {
        if (date == null || date.trim().isEmpty()) return true; // optional
        return date.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    /**
     * Validate phone number: 10 digits starting with 6-9
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return true; // optional
        return phone.matches("[6-9]\\d{9}");
    }

    /**
     * Validate email format.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Check if string is not empty.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validate username: 3-50 chars, alphanumeric + underscore.
     */
    public static boolean isValidUsername(String username) {
        if (username == null) return false;
        return username.matches("[A-Za-z0-9_]{3,50}");
    }

    /**
     * Validate password strength. Returns strength level:
     * 0=empty, 1=weak, 2=medium, 3=strong
     */
    public static int getPasswordStrength(String password) {
        if (password == null || password.isEmpty()) return 0;
        int score = 0;
        if (password.length() >= 6) score++;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) score++;

        if (score <= 1) return 1;
        if (score <= 3) return 2;
        return 3;
    }

    /**
     * Get password strength label.
     */
    public static String getPasswordStrengthLabel(String password) {
        switch (getPasswordStrength(password)) {
            case 0: return "";
            case 1: return "WEAK";
            case 2: return "MEDIUM";
            case 3: return "STRONG";
            default: return "";
        }
    }
}
