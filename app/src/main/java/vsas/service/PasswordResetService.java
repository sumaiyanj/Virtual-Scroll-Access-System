package vsas.service;

import vsas.model.User;
import vsas.storage.UserRepository;

public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordHasher passwordHasher) {

        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    // US-21: Get the user's security question
    public String getSecurityQuestion(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Password recovery is unavailable."));

        if (user.getSecurityQuestion() == null ||
                user.getSecurityAnswerHash() == null) {
            throw new IllegalArgumentException(
                    "Password recovery is unavailable.");
        }

        return user.getSecurityQuestion();
    }

    // US-21: Reset password using security answer
    public void resetPassword(
            String username,
            String answer,
            String newPassword) {

        if (username == null || username.isBlank()
                || answer == null || answer.isBlank()
                || newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "All fields are required.");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Password recovery failed."));

        if (user.getSecurityAnswerHash() == null ||
                !passwordHasher.verify(
                        answer, user.getSecurityAnswerHash())) {

            throw new IllegalArgumentException(
                    "Password recovery failed.");
        }

        // Validate the new password
        String validationError =
                PasswordValidator.getValidationError(newPassword);

        if (validationError != null) {
            throw new IllegalArgumentException(validationError);
        }

        // Hash and save the new password
        user.setPasswordHash(passwordHasher.hash(newPassword));
        user.unlockAccount();
        userRepository.save(user);
    }
}
