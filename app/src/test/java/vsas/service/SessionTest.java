package vsas.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsas.model.User;
import vsas.model.UserType;

import static org.junit.jupiter.api.Assertions.*;

class SessionTest {

    private Session session;
    private User user;
    private User admin;

    @BeforeEach
    void setUp() {
        session = new Session();
        user = new User("jane", "hash", "Jane Doe", "jane@x.com", "0400000000", "K1", UserType.USER);
        admin = new User("boss", "hash", "Big Boss", "boss@x.com", "0400000001", "K2", UserType.ADMIN);
    }

    @Test
    void newSessionHasNobody() {
        assertFalse(session.isLoggedIn());
        assertFalse(session.isGuest());
        assertFalse(session.isAdmin());
        assertNull(session.getCurrentUser());
        assertNull(session.getUserType());
        assertEquals("", session.getDisplayName());
    }

    @Test
    void loginStoresUser() {
        session.login(user);
        assertTrue(session.isLoggedIn());
        assertFalse(session.isGuest());
        assertFalse(session.isAdmin());
        assertSame(user, session.getCurrentUser());
        assertEquals(UserType.USER, session.getUserType());
        assertEquals("Jane Doe", session.getDisplayName());
    }

    @Test
    void adminIsRecognised() {
        session.login(admin);
        assertTrue(session.isAdmin());
        assertEquals(UserType.ADMIN, session.getUserType());
    }

    @Test
    void loginWithNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> session.login(null));
    }

    @Test
    void guestSession() {
        session.startGuest();
        assertTrue(session.isGuest());
        assertFalse(session.isLoggedIn());
        assertFalse(session.isAdmin());
        assertNull(session.getCurrentUser());
        assertEquals(UserType.GUEST, session.getUserType());
        assertEquals("Guest", session.getDisplayName());
    }

    @Test
    void loggingInAfterGuestClearsGuest() {
        session.startGuest();
        session.login(user);
        assertFalse(session.isGuest());
        assertTrue(session.isLoggedIn());
    }

    @Test
    void logoutClearsUserAndGuest() {
        session.login(user);
        session.logout();
        assertFalse(session.isLoggedIn());
        assertNull(session.getCurrentUser());

        session.startGuest();
        session.logout();
        assertFalse(session.isGuest());
        assertNull(session.getUserType());
    }
}
