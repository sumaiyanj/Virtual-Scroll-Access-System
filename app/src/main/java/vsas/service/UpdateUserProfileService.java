package vsas.service;

import vsas.model.User;
import vsas.storage.UserRepository;

//User represents the account we're updating
//UserRepository handles accessing stored users
//the constructor gives service access to repo to work w/saved accounts

public class UpdateUserProfileService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher = new PasswordHasher();

    public UpdateUserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    //1. finds user by username
    //2. returns false is the user doesn't exist
    //3. rejects empty profile fields
    //4. updates their names, email, and phone number
    //5. saves the updated user to JSON file
    //6. returns true when successful

    public boolean updateProfile(
            String username,
            String fullName,
            String email,
            String phone) {

        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
            return false;
        }

        if (fullName == null || fullName.isBlank()
                || email == null || email.isBlank()
                || phone == null || phone.isBlank()) {
            return false;
        }

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);

        userRepository.save(user);
        return true;
    }


    public boolean changePassword(
            String username,
            String currentPassword,
            String newPassword) {

        // Find the logged-in user
        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
            return false;
        }

        // Verify the current password
        if (!passwordHasher.verify(
                currentPassword, user.getPasswordHash())) {
            return false;
        }

        // Validate the new password
        if (!PasswordValidator.validate(newPassword)) {
            return false;
        }

        // Prevent reusing the current password
        if (passwordHasher.verify(
                newPassword, user.getPasswordHash())) {
            return false;
        }

        // Hash and save the new password
        user.setPasswordHash(passwordHasher.hash(newPassword));
        userRepository.save(user);

        return true;
    }

}