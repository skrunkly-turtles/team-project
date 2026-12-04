package interface_adapter.password_recovery;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Observable recovery status; never stores passwords, codes, or access tokens.
 */
public final class PasswordRecoveryViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private PasswordRecoveryState state = new PasswordRecoveryState(" ", false);

    /** Replaces the current status and notifies the listeners. */
    public void setState(PasswordRecoveryState next) {
        PasswordRecoveryState previous = state;
        state = next;
        changes.firePropertyChange("state", previous, next);
    }

    /** Registers a listener for status changes. */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    /** Removes a status change listener. */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        changes.removePropertyChangeListener(listener);
    }
}
