package vsas;

import org.junit.jupiter.api.Test;
import vsas.ui.MainMenu;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class AppTest {

    @Test
    public void testMainMethodExists() throws Exception {
        Method main = App.class.getMethod("main", String[].class);

        assertNotNull(main);
        assertTrue(Modifier.isStatic(main.getModifiers()));
        assertTrue(Modifier.isPublic(main.getModifiers()));
    }

    @Test
    public void testMainMenuExists() {
        MainMenu menu = new MainMenu();

        assertNotNull(menu);
    }

    @Test
    public void testShowMainMenuExists() throws Exception {
        Method method = MainMenu.class.getMethod("showMainMenu");

        assertNotNull(method);
    }

    @Test
    public void testShowUserMenuExists() throws Exception {
        Method method = MainMenu.class.getMethod(
                "showUserMenu", String.class, String.class
        );

        assertNotNull(method);
    }
}