package interface_adapter.change_username;

import interface_adapter.ViewModel;

/** View model holding the state of the username change view. */
public final class UsernameChangeViewModel extends ViewModel<UsernameChangeState> {
    /** Creates the view model for the username change view. */
    public UsernameChangeViewModel() {
        super(new UsernameChangeState(" ", false));
    }
}
