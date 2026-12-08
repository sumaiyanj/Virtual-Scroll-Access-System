package vsas.model;

public class User {
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String phone;
    private String idKey;
    private UserType type;

    // US-20: Account lockout
    private int failedLoginAttempts = 0;
    private boolean accountLocked = false;

    // US-21: Security question for password recovery
    private String securityQuestion;
    private String securityAnswerHash;

    private User() { } // needed by Gson when loading from file

    public User(String username, String passwordHash, String fullName,
                String email, String phone, String idKey, UserType type) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.idKey = idKey;
        this.type = type;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getIdKey() { return idKey; }
    public UserType getType() { return type; }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    // US-20: Account lockout methods

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }  // returns the number of failed attempts

    public boolean isAccountLocked() {
        return accountLocked;
    } //checks whether the account is locked

    public void recordFailedLogin() {
        if (!accountLocked) {
            failedLoginAttempts++;

            if (failedLoginAttempts >= 3) {
                accountLocked = true;
            }
        }
    } // increases the failed attempt count and locks the account after 3 failures

    public void resetFailedLoginAttempts() {
        failedLoginAttempts = 0;
    }
    public void unlockAccount() {
        failedLoginAttempts = 0;
        accountLocked = false;
    }

    // US-21: Security question methods

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public String getSecurityAnswerHash() {
        return securityAnswerHash;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public void setSecurityAnswerHash(String securityAnswerHash) {
        this.securityAnswerHash = securityAnswerHash;
    }
}