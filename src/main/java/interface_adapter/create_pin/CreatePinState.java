package interface_adapter.create_pin;

/**
 * One creation-result event; distinct events may reuse an ID after a pin was deleted.
 * Each instance retains identity equality so repeated results still notify observers.
 */
public final class CreatePinState {
    private final Integer pinId;
    private final String message;

    /**
     * Captures a save result; a null ID means no successful save.
     *
     * @param pinId the saved ID, or null on failure
     * @param message user-facing creation feedback
     */
    public CreatePinState(Integer pinId, String message) {
        this.pinId = pinId;
        this.message = message;
    }

    /**
     * Returns the saved ID, or null on failure.
     *
     * @return the saved ID, or null on failure
     */
    public Integer pinId() {
        return pinId;
    }

    /**
     * Returns the user-facing creation feedback.
     *
     * @return user-facing creation feedback
     */
    public String message() {
        return message;
    }
}
