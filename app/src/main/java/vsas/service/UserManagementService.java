package vsas.service;

import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Admin-only user management. Every method checks the session first,
 * so non-admins are refused even if a screen calls these methods by mistake.
 */
public class UserManagementService {

    private final UserRepository userRepository;
    private final RegisterUserService registerUserService;
    private final Session session;

    public UserManagementService(UserRepository userRepository,
                                 RegisterUserService registerUserService,
                                 Session session) {
        this.userRepository = userRepository;
        this.registerUserService = registerUserService;
        this.session = session;
    }

    /** All users, sorted by username. */
    public List<User> listUsers() {
        requireAdmin();
        List<User> users = new ArrayList<>(userRepository.findAll());
        users.sort(Comparator.comparing(u -> u.getUsername().toLowerCase()));
        return users;
    }

    /** One user's profile. */
    public User getUser(String username) {
        requireAdmin();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }

    /** Admin adds a new general user. */
    public User createUser(String username, String password, String fullName,
                           String email, String phone, String idKey) {
        return createUser(username, password, fullName, email, phone, idKey, UserType.USER);
    }

    /**
     * Admin adds a new user of the chosen type (USER or ADMIN). Reuses
     * RegisterUserService for hashing, the duplicate username check and saving.
     */
    public User createUser(String username, String password, String fullName,
                           String email, String phone, String idKey, UserType type) {
        requireAdmin();
        if (type != UserType.USER && type != UserType.ADMIN) {
            throw new IllegalArgumentException("User type must be USER or ADMIN.");
        }
        if (isBlank(username) || isBlank(password) || isBlank(fullName)
                || isBlank(email) || isBlank(phone) || isBlank(idKey)) {
            throw new IllegalArgumentException("All fields are required.");
        }
        if (userRepository.findByIdKey(idKey).isPresent()) {
            throw new IllegalArgumentException("ID key already exists");
        }
        return registerUserService.register(username, password, fullName,
                email, phone, idKey, type);
    }

    /**
     * Admin deletes a user. An admin can't delete their own account while
     * logged in, so the system is never left without the admin using it.
     */
    public User deleteUser(String username) {
        requireAdmin();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        if (user.getUsername().equals(session.getCurrentUser().getUsername())) {
            throw new IllegalArgumentException("You cannot delete your own account while logged in.");
        }
        userRepository.delete(username);
        return user;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private void requireAdmin() {
        if (!session.isAdmin()) {
            throw new AccessDeniedException("Only admins can manage users.");
        }
    }
}
