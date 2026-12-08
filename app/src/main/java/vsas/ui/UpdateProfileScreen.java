package vsas.ui;

import vsas.service.UpdateUserProfileService;
import vsas.service.PasswordValidator;
import vsas.storage.UserRepository;
import java.util.Scanner;

public class UpdateProfileScreen {

    private final UpdateUserProfileService profileService;

    public UpdateProfileScreen(UserRepository userRepository) {
        this.profileService =
                new UpdateUserProfileService(userRepository);
    }

    public void show(Scanner scanner, String username) {

        System.out.println("\n===== Update Profile =====");
        System.out.println("1. Update Personal Information");
        System.out.println("2. Change Password");
        System.out.println("3. Back");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                System.out.print("Enter new full name: ");
                String fullName = scanner.nextLine();

                System.out.print("Enter new email: ");
                String email = scanner.nextLine();

                System.out.print("Enter new phone number: ");
                String phone = scanner.nextLine();

                boolean success = profileService.updateProfile(
                        username, fullName, email, phone
                );

                if (success) {
                    System.out.println("Profile updated successfully!");
                } else {
                    System.out.println("Profile update failed.");
                }
                break;

            case "2":
                String currentPassword =
                        PasswordInput.read(scanner, "Enter current password: ");

                String newPassword =
                        PasswordInput.read(scanner, "Enter new password: ");

                String confirmPassword =
                        PasswordInput.read(scanner, "Confirm new password: ");

                if (!newPassword.equals(confirmPassword)) {
                    System.out.println("New passwords do not match.");
                    break;
                }

                String error =
                        PasswordValidator.getValidationError(newPassword);

                if (error != null) {
                    System.out.println(error);
                    break;
                }

                boolean passwordChanged =
                        profileService.changePassword(
                                username, currentPassword, newPassword
                        );

                if (passwordChanged) {
                    System.out.println("Password updated successfully!");
                } else {
                    System.out.println(
                            "Password change failed. Check your current password or choose a different password."
                    );
                }
                break;

            case "3":
                return;

            default:
                System.out.println("Invalid option.");
        }
    }
}