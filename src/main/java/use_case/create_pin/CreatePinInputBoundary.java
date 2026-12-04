package use_case.create_pin;

import use_case.pin_details.PinCreationDraft;

/**
 * Creates a persisted pin from a completed unsaved draft.
 */
public interface CreatePinInputBoundary {
    /**
     * Validates and saves the draft for the authenticated user.
     */
    void execute(PinCreationDraft draft);
}
