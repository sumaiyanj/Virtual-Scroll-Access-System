package vsas.service;

import org.mindrot.jbcrypt.BCrypt;
//hash() converts a password into a secure BCrypt hash using a random salt
//gensalt(12) sets the BCrypt work factor to 12
//verify() checks whether an entered password matches the stored hash
//checkpw() performs the password verification without storing or comparing plaintext passwords directly
public class PasswordHasher {

    public String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }

        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(password, storedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
