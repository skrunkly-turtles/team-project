package interface_adapter.create_pin;

import use_case.create_pin.CreatePinInputBoundary;
import use_case.pin_details.PinCreationDraft;

/**
 * Routes a completed details draft to the creation use case.
 */
public final class CreatePinController {
    private final CreatePinInputBoundary input;

    /**
     * Connects the controller to its input boundary.
     */
    public CreatePinController(CreatePinInputBoundary input) {
        this.input = input;
    }

    /**
     * Saves the current immutable draft.
     */
    public void execute(PinCreationDraft draft) {
        input.execute(draft);
    }
}
