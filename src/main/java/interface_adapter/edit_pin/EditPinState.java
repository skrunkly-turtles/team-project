package interface_adapter.edit_pin;

/**
 * Immutable display state for the edit-pin form.
 */
public record EditPinState(String message, boolean success) {
    /** Creates the edit pin state. */
    public EditPinState() {
        this("", false);
    }

}