package use_case.password_recovery;

/**
 * Starts a one-time local callback before an email with a redirect is sent.
 */
public interface RecoveryRedirectService {
        /**
     * Returns the exact, allow-listed redirect URL for this request.
     *
     * @return the exact, allow-listed redirect URL for this request.
     */
    String prepare(String email);
}
