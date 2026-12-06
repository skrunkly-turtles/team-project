package use_case.account_settings;

import java.util.Objects;
import use_case.session.CurrentUserSession;

/**
 * Pure account rules; does not edit the team's User, Pin, or friendship models.
 */
public final class AccountSettingsInteractor implements AccountSettingsInputBoundary {
    private final AccountSettingsGateway gateway;
    private final AvatarEncoder encoder;
    private final CurrentUserSession session;
    private final AccountSettingsOutputBoundary output;

    /** Creates the interactor for the account settings use case. */
    public AccountSettingsInteractor(AccountSettingsGateway gateway, AvatarEncoder encoder,
                                     CurrentUserSession session,
                                         AccountSettingsOutputBoundary output) {
        this.gateway = Objects.requireNonNull(gateway);
        this.encoder = Objects.requireNonNull(encoder);
        this.session = Objects.requireNonNull(session);
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public void load() {
        execute(null, "");
    }

    @Override
    public void saveProfile(String displayName, String bio) {
        String name = displayName == null ? "" : displayName.strip();
        String about = bio == null ? "" : bio.strip();
        if (name.length() > 60 || about.length() > 280) {
            output.error("Display name must be at most 60 characters; bio at most 280.");
            return;
        }
        execute(old -> old.withProfile(name, about), "Profile updated.");
    }

    @Override
    public void saveAvatar(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0 || imageBytes.length > 4 * 1024 * 1024) {
            output.error("Choose a PNG or JPEG image smaller than 4 MB.");
            return;
        }
        try {
            String encoded = encoder.encode(imageBytes);
            execute(old -> old.withAvatar(encoded), "Profile photo updated.");
        } catch (RuntimeException exception) {
            output.error("Could not read that photo. Choose a PNG or JPEG image.");
        }
    }

    @Override
    public void removeAvatar() {
        execute(old -> old.withAvatar(""), "Profile photo removed.");
    }

    @Override
    public void saveLogoutConfirmation(boolean enabled) {
        execute(old -> old.withLogoutConfirmation(enabled), "Preference saved.");
    }

    private synchronized void execute(java.util.function.UnaryOperator<AccountSettings> transform,
        String message) {
        String username = session.getCurrentUsername();
        if (username == null) {
            output.error("Sign in to manage your account.");
            return;
        }
        try {
            AccountSettings previous = gateway.load(username);
            AccountSettings result = transform == null ? previous : transform.apply(previous);
            if (transform != null) {
                gateway.save(username, result);
            }
            // Never disclose a previous user's profile if logout/login raced a network call.
            if (username.equals(session.getCurrentUsername())) {
                output.present(result, message);
            }
        } catch (RuntimeException exception) {
            if (username.equals(session.getCurrentUsername())) {
                output.error("Could not update account settings. Please try again.");
            }
        }
    }
}
