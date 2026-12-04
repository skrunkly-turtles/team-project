package interface_adapter.signup;

/**
 * Immutable signup view state, excluding secret credentials.
 */
public record SignupState(String message) {
    /**
     * Stores a user-visible status or error message.
     */
    public SignupState {
    }

    /**
     * Returns status/error text.
     */
    @Override
    public String message() {
        return message;
    }
}
