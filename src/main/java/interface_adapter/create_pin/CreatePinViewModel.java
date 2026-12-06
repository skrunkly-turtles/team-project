package interface_adapter.create_pin;

import interface_adapter.ViewModel;

/**
 * Observable creation feedback for the details form and map.
 */
public final class CreatePinViewModel extends ViewModel<CreatePinState> {
    /**
     * Starts without a saved pin or a message.
     */
    public CreatePinViewModel() {
        super(new CreatePinState(null, ""));
    }
}
