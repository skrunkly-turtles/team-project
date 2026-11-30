package interface_adapter.create_pin;

import use_case.create_pin.CreatePinOutputBoundary;
import use_case.create_pin.CreatePinOutputData;

/** Publishes save success or errors without changing the user's draft. */
public final class CreatePinPresenter implements CreatePinOutputBoundary {
  private final CreatePinViewModel model;
  /** Connects the result to observable form state. */
  public CreatePinPresenter(CreatePinViewModel model) { this.model = model; }
  /** Announces a saved pin. */
  @Override
  public void prepareSuccessView(CreatePinOutputData result) {
    model.setState(new CreatePinState(result.pinId(), "Pin #" + result.pinId() + " created."));
  }
  /** Keeps failed creation distinct from an earlier success. */
  @Override
  public void prepareFailureView(String message) { model.setState(new CreatePinState(null, message)); }
}
