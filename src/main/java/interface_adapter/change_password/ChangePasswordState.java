package interface_adapter.change_password;

/**
 * Immutable status message shown on the change-password screen.
 */
public record ChangePasswordState(String message) {
    /**
     * Creates a state with a human-readable message.
     */
    public ChangePasswordState {
    }

    /**
     * Returns the most recent message.
     */
    @Override
    public String message() {
        return message;
    }
}
