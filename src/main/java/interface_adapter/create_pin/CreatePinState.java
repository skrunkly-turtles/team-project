package interface_adapter.create_pin;

/**
 * One creation-result event; distinct events may reuse an ID after a pin was deleted.
 */
public record CreatePinState(Integer pinId, String message) {
    /**
     * Captures a save result; a null ID means no successful save.
     */
    public CreatePinState {
    }

        /**
     * Returns the saved ID, or null on failure.
     *
     * @return the saved ID, or null on failure
     */
    @Override
    public Integer pinId() {
        return pinId;
    }

        /**
     * Returns the user-facing creation feedback.
     *
     * @return user-facing creation feedback
     */
    @Override
    public String message() {
        return message;
    }
}
