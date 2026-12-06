package data_access.supabase;

import java.util.Objects;
import use_case.password_recovery.PasswordRecoveryGateway;

/**
 * Supabase Auth adapter: never stores recovery tokens in the normal user session.
 */
public final class SupabasePasswordRecoveryGateway implements PasswordRecoveryGateway {
    private final SupabaseAuthClient auth;

    /** Creates the gateway for the Supabase password recovery feature. */
    public SupabasePasswordRecoveryGateway(SupabaseAuthClient auth) {
        this.auth = Objects.requireNonNull(auth, "auth");
    }

    @Override
    public void requestRecovery(String email, String redirectUrl) {
        auth.sendPasswordRecoveryEmail(email, redirectUrl);
    }

    @Override
    public void resetFromSession(String email, String accessToken, String password) {
        String actual = auth.emailForToken(accessToken);
        if (!email.equalsIgnoreCase(actual)) {
            throw new IllegalArgumentException("Recovery session belongs to a different account");
        }
        auth.changePassword(accessToken, password);
        try {
            discardSession(accessToken);
        } catch (RuntimeException ignored) {
            // Sign-out is best effort after the password has already changed.
        }
    }

    @Override
    public void discardSession(String accessToken) {
        auth.signOut(accessToken);
    }
}
