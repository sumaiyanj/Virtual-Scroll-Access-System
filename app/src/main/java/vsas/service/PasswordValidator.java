package vsas.service;
//validate() checks whether a pw meets the requirements
//password.length() checks for 8-14 char
//Character.isUpperCase() checks for capital letters
//Character.isLowerCase() checks for lowercase letters
//Character.isDigit() checks for numbers
//hasSpecial checks for non-letter, non-number, non-whitespace character
//return gives true for valid pw and false otherwise

public class PasswordValidator {

    public static boolean validate(String password) {
        if (password == null) {
            return false;
        }

        if (password.length() < 8 || password.length() > 14) {
            return false;
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasNumber = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (Character.isDigit(c)) {
                hasNumber = true;
            } else if (!Character.isWhitespace(c)) {
                hasSpecial = true;
            }
        }

        return hasUppercase && hasLowercase
                && hasNumber && hasSpecial;
    }

    public static String getValidationError(String password) {
        if (password == null) {
            return "Password cannot be null.";
        }

        if (password.length() < 8 || password.length() > 14) {
            return "Password must be between 8 and 14 characters.";
        }

        if (!password.matches(".*[A-Z].*")) {
            return "Password must contain an uppercase letter.";
        }

        if (!password.matches(".*[a-z].*")) {
            return "Password must contain a lowercase letter.";
        }

        if (!password.matches(".*[0-9].*")) {
            return "Password must contain a number.";
        }

        if (!password.matches(".*[^a-zA-Z0-9\\s].*")) {
            return "Password must contain a special character.";
        }

        return null;
    }
}