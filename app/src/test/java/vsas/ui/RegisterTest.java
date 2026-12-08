package vsas.ui;

import org.junit.jupiter.api.Test;

import vsas.service.RegisterUserService;
import vsas.storage.UserRepository;
import vsas.service.PasswordHasher;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

public class RegisterTest {

    private String testRegister(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            UserRepository repository =
                    new UserRepository(tempDir.resolve("users.json"));

            RegisterUserService service =
                    new RegisterUserService(repository, new PasswordHasher());

            Register register = new Register(service);
            register.showRegister(new Scanner(input));

            return output.toString();
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testRegistrationScreen() {
        String output = testRegister(
                "Mae\nmae\ntest123\nmae@email.com\n0412345678\nID001\n"
        );

        assertTrue(output.contains("===== Register Account ====="));
        assertTrue(output.contains("Full Name:"));
        assertTrue(output.contains("Username:"));
        assertTrue(output.contains("Password:"));
        assertTrue(output.contains("Email:"));
        assertTrue(output.contains("Phone Number:"));
        assertTrue(output.contains("Unique ID Key:"));
    }

    @Test
    public void testAllFieldsEntered() {
        String output = testRegister(
                "Mae\nmae\nTest123!\nmae@email.com\n0412345678\nID001\nWhat is your pet's name?\nBuddy\n"
        );

        assertTrue(output.contains("Registration successful!"));
    }

    @Test
    public void testEmptyName() {
        String output = testRegister(
                "\nmae\nTest123!\nmae@email.com\n0412345678\nID001\n"
        );

        assertTrue(output.contains("All fields are required."));
    }

    @Test
    public void testEmptyPassword() {
        String output = testRegister(
                "Mae\nmae\n\nmae@email.com\n0412345678\nID001\n"
        );

        assertTrue(output.contains("All fields are required."));
    }

    @Test
    public void testEmptyIDKey() {
        String output = testRegister(
                "Mae\nmae\ntest123\nmae@email.com\n0412345678\n\n"
        );

        assertTrue(output.contains("All fields are required."));
    }

    @TempDir
    Path tempDir;
}