package vsas.service;

import vsas.model.User;
import vsas.model.UserType;

/**
 * Remembers who is using the app right now: a logged-in user, a guest, or nobody.
 */
public class Session {

    private User currentUser;
    private boolean guest;

    /** Start a session for a user who has logged in. */
    public void login(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        this.currentUser = user;
        this.guest = false;
    }

    /** Start a view-only guest session. */
    public void startGuest() {
        this.currentUser = null;
        this.guest = true;
    }

    /** End the session, whether it was a user or a guest. */
    public void logout() {
        this.currentUser = null;
        this.guest = false;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isGuest() {
        return guest;
    }

    public boolean isAdmin() {
        return isLoggedIn() && currentUser.getType() == UserType.ADMIN;
    }

    /** The logged-in user, or null for guests and when nobody is logged in. */
    public User getCurrentUser() {
        return currentUser;
    }

    /** USER or ADMIN when logged in, GUEST for guests, null when nobody is using the app. */
    public UserType getUserType() {
        if (isLoggedIn()) {
            return currentUser.getType();
        }
        return guest ? UserType.GUEST : null;
    }

    /** The name to show on screen. */
    public String getDisplayName() {
        if (isLoggedIn()) {
            return currentUser.getFullName();
        }
        return guest ? "Guest" : "";
    }
}
