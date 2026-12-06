package interface_adapter.delete_pin;

/**
 * Immutable display state for the latest delete attempt.
 */
public record DeletePinState(String message, boolean success) {
    /** Creates the delete pin state. */
    public DeletePinState() {
        this("", false);
    }

}