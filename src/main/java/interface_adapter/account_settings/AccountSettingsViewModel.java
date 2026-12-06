package interface_adapter.account_settings;

import interface_adapter.ViewModel;

/**
 * Observable account details shared by profile, settings and edit-profile views.
 */
public final class AccountSettingsViewModel extends ViewModel<AccountSettingsState> {
    /** Creates the view model for the account settings view. */
    public AccountSettingsViewModel() {
        super(new AccountSettingsState(null, ""));
    }

    /** Clears the stored settings state. */
    public void clear() {
        setState(new AccountSettingsState(null, ""));
    }
}
