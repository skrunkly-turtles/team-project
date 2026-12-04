package use_case.change_password;

/**
 * The non-sensitive result of a successful password change.
 */
public record ChangePasswordOutputData(String username) {
    /**
     * Records which signed-in user changed their password.
     */
    public ChangePasswordOutputData {
    }

    /**
     * Returns the account's public username.
     */
    @Override
    public String username() {
        return username;
    }
}
