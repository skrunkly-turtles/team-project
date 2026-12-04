package data_access;

import java.util.Objects;
import use_case.change_username.UsernameChangeGateway;

/**
 * Renames all legacy username references; settings use their own file.
 */
public final class JsonUsernameChangeGateway implements UsernameChangeGateway {
    private final JsonUserDataAccessObject users;
    private final JsonAccountSettingsGateway settings;
    private final InMemoryCurrentUserSession session;

    /** Creates the gateway for the JSON username change feature. */
    public JsonUsernameChangeGateway(JsonUserDataAccessObject users,
                                     JsonAccountSettingsGateway settings,
                                         InMemoryCurrentUserSession session) {
        this.users = Objects.requireNonNull(users);
        this.settings = Objects.requireNonNull(settings);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public synchronized void changeUsername(String oldName, String newName) {
        if (!oldName.equals(session.getCurrentUsername())) {
            throw new IllegalStateException("Signed-in account changed");
        }
        if (users.existsByName(newName)) {
            throw new IllegalStateException("Username already exists");
        }
        // Move the small settings file first. Roll it back if the accounts snapshot rejects the
        // change.
        settings.moveAccountSettings(oldName, newName);
        try {
            users.renameUsername(oldName, newName);
        } catch (RuntimeException exception) {
            try {
                settings.moveAccountSettings(newName, oldName);
            } catch (RuntimeException rollbackFailure) {
                exception.addSuppressed(rollbackFailure);
            }
            throw exception;
        }
        // If logout raced the write, never sign the user back in implicitly.
        if (oldName.equals(session.getCurrentUsername())) {
            session.signIn(newName);
        }
    }
}
