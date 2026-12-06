package interface_adapter.password_recovery;

import javax.swing.SwingUtilities;
import use_case.password_recovery.PasswordRecoveryOutputBoundary;

/**
 * Adapts recovery outcomes to the observable Swing view model.
 */
public final class PasswordRecoveryPresenter implements PasswordRecoveryOutputBoundary {
    private final PasswordRecoveryViewModel model;

    /** Creates the presenter that updates the password recovery view model. */
    public PasswordRecoveryPresenter(PasswordRecoveryViewModel model) {
        this.model = model;
    }

    @Override
    public void requestSent() {
        publish("If an account matches, a recovery email will arrive shortly.", false);
    }

    @Override
    public void passwordChanged() {
        publish("Password changed. Return to login and use your new password.", true);
    }

    @Override
    public void prepareFailView(String message) {
        publish(message, false);
    }

    private void publish(String message, boolean finished) {
        Runnable update = () -> model.setState(new PasswordRecoveryState(message, finished));
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }
}
