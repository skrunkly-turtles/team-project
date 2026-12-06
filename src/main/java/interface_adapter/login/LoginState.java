package interface_adapter.login;

/**
 * Immutable login-screen state excluding the typed password.
 */
public record LoginState(String message) {
    /**
     * Stores a user-visible status or error message.
     */
    public LoginState {
    }

    /**
     * Returns the current message.
     */
    @Override
    public String message() {
        return message;
    }
}
