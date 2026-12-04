package interface_adapter.account_settings;

import java.util.Objects;
import javax.swing.SwingUtilities;
import use_case.account_settings.AccountSettings;
import use_case.account_settings.AccountSettingsOutputBoundary;
import use_case.session.CurrentUserSession;

/**
 * Publishes account-only state on Swing's event dispatch thread.
 */
public final class AccountSettingsPresenter implements AccountSettingsOutputBoundary {
    private final AccountSettingsViewModel model;
    private final CurrentUserSession session;

    /** Creates the presenter that updates the account settings view model. */
    public AccountSettingsPresenter(AccountSettingsViewModel model, CurrentUserSession session) {
        this.model = Objects.requireNonNull(model);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public void present(AccountSettings settings, String message) {
        publish(new AccountSettingsState(settings, message));
    }

    @Override
    public void error(String message) {
        String owner = session.getCurrentUsername();
        Runnable update = () -> {
            if (owner != null && owner.equals(session.getCurrentUsername())) {
                model.setState(new AccountSettingsState(model.getState().details(), message));
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }

    private void publish(AccountSettingsState next) {
        String owner = session.getCurrentUsername();
        Runnable update = () -> {
            if (owner != null && owner.equals(session.getCurrentUsername())) {
                model.setState(next);
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }
}
