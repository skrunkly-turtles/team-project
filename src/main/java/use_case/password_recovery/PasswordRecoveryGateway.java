package use_case.password_recovery;

/**
 * Recovery operations implemented by an external identity provider.
 */
public interface PasswordRecoveryGateway {
    /**
     * Requests a recovery email without revealing whether an account exists.
     */
    void requestRecovery(String email, String redirectUrl);

    /**
     * Updates the password using a verified temporary Supabase session.
     */
    void resetFromSession(String email, String accessToken, String password);

    /**
     * Discards a temporary recovery session on cancel or completion.
     */
    void discardSession(String accessToken);
}
