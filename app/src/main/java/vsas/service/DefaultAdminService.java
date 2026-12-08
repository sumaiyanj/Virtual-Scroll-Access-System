package vsas.service;

import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

/**
 * Makes sure there is always an admin account, so the app can be managed on first run.
 */
public class DefaultAdminService {

    public static final String USERNAME = "admin";
    public static final String PASSWORD = "admin123";
    public static final String ID_KEY = "ADMIN-001";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public DefaultAdminService(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Creates the default admin if no admin exists yet. Safe to call on every startup.
     *
     * @return true if an admin was created, false if one already existed
     */
    public boolean createDefaultAdminIfMissing() {
        boolean adminExists = userRepository.findAll().stream()
                .anyMatch(u -> u.getType() == UserType.ADMIN);
        if (adminExists) {
            return false;
        }

        User admin = new User(USERNAME, passwordHasher.hash(PASSWORD), "Administrator",
                "admin@vsas.local", "0000000000", ID_KEY, UserType.ADMIN);
        userRepository.save(admin);
        return true;
    }
}
