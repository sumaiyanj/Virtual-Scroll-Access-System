package vsas.ui;

import java.io.Console;
import java.util.Scanner;

public final class PasswordInput {

    private PasswordInput() { }

    public static String read(Scanner scanner, String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword(prompt);
            return chars == null ? "" : new String(chars);
        }
        System.out.print(prompt);
        return scanner.nextLine();
    }
}