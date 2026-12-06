package use_case.password_recovery;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Validates recovery requests and password updates, independent of Swing or HTTP.
 */
public final class PasswordRecoveryInteractor implements PasswordRecoveryInputBoundary {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final PasswordRecoveryGateway gateway;
    private final PasswordRecoveryOutputBoundary presenter;

    /** Creates the interactor for the password recovery use case. */
    public PasswordRecoveryInteractor(PasswordRecoveryGateway gateway,
                                      PasswordRecoveryOutputBoundary presenter) {
        this.gateway = Objects.requireNonNull(gateway, "gateway");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void requestRecovery(String email, String redirectUrl) {
        if (!validEmail(email)) {
            presenter.prepareFailView("Enter a valid email address.");
            return;
        }
        try {
            gateway.requestRecovery(normalize(email), redirectUrl);
            presenter.requestSent();
        } catch (RuntimeException exception) {
            // Don't reveal whether an account exists or expose remote error details.
            presenter.prepareFailView("Could not request recovery now. Try again later.");
        }
    }

    @Override
    public void resetFromSession(String email, String accessToken,
                                 String password, String confirmation) {
        if (!validEmail(email) || accessToken == null || accessToken.isBlank()) {
            presenter.prepareFailView("Recovery session is missing. Request another email.");
        } else if (password == null || password.length() < 8) {
            presenter.prepareFailView("New password must contain at least 8 characters.");
        } else if (!password.equals(confirmation)) {
            presenter.prepareFailView("Passwords do not match.");
        } else {
            try {
                gateway.resetFromSession(normalize(email), accessToken, password);
                presenter.passwordChanged();
            } catch (RuntimeException exception) {
                presenter.prepareFailView(
                    "Could not change the password. Request a new link if needed.");
            }
        }
    }

    @Override
    public void discardSession(String accessToken) {
        if (accessToken != null && !accessToken.isBlank()) {
            try {
                gateway.discardSession(accessToken);
            } catch (RuntimeException ignored) {
                // A failed sign-out must not crash the UI.
            }
        }
    }

    private static boolean validEmail(String email) {
        return email != null && email.length() <= 254 && EMAIL.matcher(email.trim()).matches();
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
