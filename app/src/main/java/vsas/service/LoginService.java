package vsas.service;

import vsas.model.User;
import vsas.storage.UserRepository;

import java.util.Optional;

/**
 * Checks login details against the saved users.
 */
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public LoginService(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    /**
     * @return the user whose username and password match
     * @throws AuthException if a field is empty or the details are wrong
     */
    public User login(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new AuthException("Username and password cannot be empty.");
        }

        Optional<User> user = userRepository.findByUsername(username);

        // Same message for "no such user" and "wrong password",
        // so nobody can use the login screen to find out which usernames exist.
        // US-20: Account lockout after 3 failed attempts

        if (user.isEmpty()) {
            throw new AuthException("Invalid username or password.");
        } //checks whether username exists in the system. if it doesn't, login is rejected

        User foundUser = user.get();

        // before checking the password, the system checks whether the account is already locked.
        //if it is, the user cannot log in, even with the correct password
        if (foundUser.isAccountLocked()) {
            throw new AuthException("Account is locked. Please reset your password.");
        }

        // Check password:
        //passwordHasher.verify() checks whether the entered password matches the stored password hash
        //recordFailedLogin() increases the failed login counter by 1.
        //userRepository.save() saves the updated counter to the JSON file
        if (!passwordHasher.verify(password, foundUser.getPasswordHash())) {
            foundUser.recordFailedLogin();
            userRepository.save(foundUser);
            //once the user enters an incorrect password 3 times, the account is locked
            if (foundUser.isAccountLocked()) {
                throw new AuthException("Account is locked. Please reset your password.");
            }

            throw new AuthException("Invalid username or password.");
        }

        // if the correct pw is entered before the account becomes locked, the failed attempt counter
        //resets to 0 and user logs in successfully
        foundUser.resetFailedLoginAttempts();
        userRepository.save(foundUser);

        return foundUser;
    }
}
