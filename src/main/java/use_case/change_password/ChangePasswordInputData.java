package use_case.change_password;

/**
 * Password-change form data passed from the controller to the interactor.
 */
public record ChangePasswordInputData(String currentPassword, String newPassword,
    String repeatedPassword) {
    /**
     * Creates a request without including an untrusted username.
     */
    public ChangePasswordInputData {
    }

    /**
     * Returns the password supplied to prove account ownership.
     */
    @Override
    public String currentPassword() {
        return currentPassword;
    }

    /**
     * Returns the requested replacement password.
     */
    @Override
    public String newPassword() {
        return newPassword;
    }

    /**
     * Returns the new password confirmation.
     */
    @Override
    public String repeatedPassword() {
        return repeatedPassword;
    }
}
