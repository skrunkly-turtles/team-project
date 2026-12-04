package use_case.password_recovery;

/**
 * Presents non-sensitive password recovery outcomes.
 */
public interface PasswordRecoveryOutputBoundary {
    /** Presents that the recovery email was sent. */
    void requestSent();

    /** Presents that the password was changed. */
    void passwordChanged();

    /** Presents the password recovery failure message. */
    void prepareFailView(String message);
}
