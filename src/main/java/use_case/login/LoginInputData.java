package use_case.login;

/**
 * Credentials submitted from the login screen.
 */
public record LoginInputData(String username, String password) {
    /**
     * Stores the submitted credentials.
     */
    public LoginInputData {
    }

    /**
     * Returns the supplied username.
     */
    @Override
    public String username() {
        return username;
    }

    /**
     * Returns the supplied password.
     */
    @Override
    public String password() {
        return password;
    }
}
