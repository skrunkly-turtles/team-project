package interface_adapter.add_friend;

/**
 * Immutable, non-sensitive display state for the add-friend widget.
 */
public record AddFriendState(String message, boolean success) {
    /**
     * Creates the initial state, with no message.
     */
    public AddFriendState() {
        this("", false);
    }

    /**
     * Creates a state describing the latest outcome.
     */
    public AddFriendState {
    }

    /**
     * Returns the message to show, or an empty string.
     */
    @Override
    public String message() {
        return message;
    }

    /**
     * Returns whether the latest request succeeded.
     */
    @Override
    public boolean success() {
        return success;
    }
}