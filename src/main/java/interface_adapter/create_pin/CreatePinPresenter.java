package interface_adapter.create_pin;

import use_case.create_pin.CreatePinOutputBoundary;
import use_case.create_pin.CreatePinOutputData;

/**
 * Publishes save success or errors without changing the user's draft.
 */
public final class CreatePinPresenter implements CreatePinOutputBoundary {
    private final CreatePinViewModel model;
    private final java.util.function.Consumer<Runnable> dispatch;

    /**
     * Connects the result to observable form state.
     */
    public CreatePinPresenter(CreatePinViewModel model) {
        this(model, Runnable::run);
    }

    /**
     * Dispatches online results onto Swing's event thread while preserving synchronous local saves.
     */
    public CreatePinPresenter(CreatePinViewModel model,
        java.util.function.Consumer<Runnable> dispatch) {
        this.model = model;
        this.dispatch = dispatch;
    }

    /**
     * Announces a saved pin.
     */
    @Override
    public void prepareSuccessView(CreatePinOutputData result) {
        dispatch.accept(() ->
            model.setState(
                new CreatePinState(result.pinId(), "Pin #" + result.pinId() + " created.")));
    }

    /**
     * Keeps failed creation distinct from an earlier success.
     */
    @Override
    public void prepareFailureView(String message) {
        dispatch.accept(() -> model.setState(new CreatePinState(null, message)));
    }
}
