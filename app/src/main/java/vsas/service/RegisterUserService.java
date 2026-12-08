package vsas.service;
import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

/*when someone registers an account our service should:
- receive their username and password
- check that the information is valid
- check whether the username already exists
- hash the password using PasswordHasher
- save the new user

*/

public class RegisterUserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public RegisterUserService(UserRepository userRepository,
                               PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }


    public User register(String username, String password,
                         String fullName, String email,
                         String phone, String idKey, UserType type) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        String validationError =
                PasswordValidator.getValidationError(password);

        if (validationError != null) {
            throw new IllegalArgumentException(validationError);
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (idKey == null || idKey.isBlank()) {
            throw new IllegalArgumentException("ID key cannot be empty");
        }

        if (userRepository.findByIdKey(idKey).isPresent()) {
            throw new IllegalArgumentException("ID key already exists");
        }

        String passwordHash = passwordHasher.hash(password);

        User newUser = new User(username, passwordHash,
                fullName, email, phone, idKey, type);

        userRepository.save(newUser);

        return newUser;
    }

    // US-21: Set up a security question for password recovery
    public void setSecurityQuestion(
            String username,
            String question,
            String answer) {

        if (username == null || username.isBlank()
                || question == null || question.isBlank()
                || answer == null || answer.isBlank()) {
            throw new IllegalArgumentException(
                    "Security question and answer cannot be empty.");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found."));

        user.setSecurityQuestion(question);
        user.setSecurityAnswerHash(passwordHasher.hash(answer));

        userRepository.save(user);
    }
}