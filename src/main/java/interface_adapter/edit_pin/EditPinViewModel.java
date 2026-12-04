package interface_adapter.edit_pin;

import interface_adapter.ViewModel;

/** View model holding the state of the edit pin view. */
public final class EditPinViewModel extends ViewModel<EditPinState> {
    /** Creates the view model for the edit pin view. */
    public EditPinViewModel() {
        super(new EditPinState());
    }
}