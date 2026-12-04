package use_case.password_recovery;

/**
 * Public input boundary for unauthenticated account recovery.
 */
public interface PasswordRecoveryInputBoundary {
    /** Sends a recovery email that redirects to the given URL. */
    void requestRecovery(String email, String redirectUrl);

    /** Resets the password using the temporary recovery session. */
    void resetFromSession(String email, String accessToken, String password,
                          String confirmation);

    /** Discards the temporary recovery session. */
    void discardSession(String accessToken);
}
