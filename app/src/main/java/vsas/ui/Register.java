
package vsas.ui;

import java.util.Scanner;
import vsas.model.UserType;
import vsas.service.RegisterUserService;

public class Register {

    private final RegisterUserService service;

    public Register(RegisterUserService service) {
        this.service = service;
    }

    public void showRegister(Scanner scanner) {
        System.out.println("\n===== Register Account =====");

        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();

        System.out.print("Username: ");
        String username = scanner.nextLine();

        String password = PasswordInput.read(scanner, "Password: ");

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Phone Number: ");
        String phone = scanner.nextLine();

        System.out.print("Unique ID Key: ");
        String idKey = scanner.nextLine();

        if (fullName.isBlank() || username.isBlank()
                || password.isBlank() || email.isBlank()
                || phone.isBlank() || idKey.isBlank()) {

            System.out.println("All fields are required.");
            return;
        }

        try {
            service.register(
                    username,
                    password,
                    fullName,
                    email,
                    phone,
                    idKey,
                    UserType.USER
            );

            System.out.print("Security Question: ");
            String question = scanner.nextLine();

            System.out.print("Security Answer: ");
            String answer = scanner.nextLine();

            service.setSecurityQuestion(username, question, answer);
            System.out.println("Registration successful!");

        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }
}
