package interface_adapter.account_settings;

import interface_adapter.ViewManagerModel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import use_case.account_settings.AccountSettingsInputBoundary;

/**
 * Non-blocking Swing controller for separate account settings use cases.
 */
public final class AccountSettingsController {
    private final AccountSettingsInputBoundary actions;
    private final ViewManagerModel navigator;
    private final AccountSettingsViewModel model;

    /** Creates the controller for the account settings use case. */
    public AccountSettingsController(AccountSettingsInputBoundary actions,
                                     ViewManagerModel navigator, AccountSettingsViewModel model) {
        this.actions = Objects.requireNonNull(actions);
        this.navigator = Objects.requireNonNull(navigator);
        this.model = Objects.requireNonNull(model);
    }

    /** Loads the settings of the signed-in user. */
    public void load() {
        run(actions::load);
    }

    /** Saves the display name and bio. */
    public void saveProfile(String name, String bio) {
        run(() -> actions.saveProfile(name, bio));
    }

    /** Saves the image at the given path as the profile photo. */
    public void savePhoto(Path imagePath) {
        run(() -> {
            try {
                if (!Files.isRegularFile(imagePath) || Files.size(imagePath) > 4 * 1024 * 1024) {
                    showError("Choose a PNG or JPEG photo smaller than 4 MB.");
                    return;
                }
                actions.saveAvatar(Files.readAllBytes(imagePath));
            } catch (java.io.IOException exception) {
                showError("Could not read the selected photo.");
            }
        });
    }

    /** Removes the profile photo. */
    public void removePhoto() {
        run(actions::removeAvatar);
    }

    /** Saves whether logging out asks for confirmation. */
    public void saveConfirmLogout(boolean enabled) {
        run(() -> actions.saveLogoutConfirmation(enabled));
    }

    /** Shows the account settings screen. */
    public void showSettings() {
        navigator.show("account-settings");
    }

    /** Shows the edit profile screen. */
    public void showEditProfile() {
        navigator.show("edit-profile");
    }

    /** Shows the profile screen. */
    public void showProfile() {
        navigator.show("profile");
    }

    /** Shows the change password screen. */
    public void showChangePassword() {
        navigator.show("change-password");
    }

    /** Returns whether logging out asks for confirmation. */
    public boolean shouldConfirmLogout() {
        return model.getState().details().confirmLogout();
    }

    private void showError(String message) {
        javax.swing.SwingUtilities.invokeLater(() -> model.setState(
                new AccountSettingsState(model.getState().details(), message)));
    }

    private static void run(Runnable task) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                task.run();
                return null;
            }
        }.execute();
    }
}
