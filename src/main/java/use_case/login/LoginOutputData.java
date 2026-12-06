package use_case.login;

/**
 * Non-sensitive result of successful authentication.
 */
public record LoginOutputData(String username) {
    /**
     * Stores the username allowed to enter the application.
     */
    public LoginOutputData {
    }

    /**
     * Returns the authenticated username.
     */
    @Override
    public String username() {
        return username;
    }
}
