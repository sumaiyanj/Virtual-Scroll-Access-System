package vsas;

import vsas.service.DefaultAdminService;
import vsas.service.PasswordHasher;
import vsas.storage.UserRepository;
import vsas.ui.MainMenu;

import java.nio.file.Path;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        UserRepository userRepository = new UserRepository(Path.of("data", "users.json"));
        new DefaultAdminService(userRepository, new PasswordHasher()).createDefaultAdminIfMissing();

        MainMenu menu = new MainMenu(new Scanner(System.in), userRepository);
        menu.showMainMenu();
    }
}
