package interface_adapter.account_settings;

import interface_adapter.ViewManagerModel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import javax.swing.SwingWorker;
import use_case.account_settings.AccountSettingsInputBoundary;

/** Non-blocking Swing controller for separate account settings use cases. */
public final class AccountSettingsController {
  private final AccountSettingsInputBoundary actions;
  private final ViewManagerModel navigator;
  private final AccountSettingsViewModel model;

  public AccountSettingsController(AccountSettingsInputBoundary actions,
      ViewManagerModel navigator, AccountSettingsViewModel model) {
    this.actions = Objects.requireNonNull(actions);
    this.navigator = Objects.requireNonNull(navigator);
    this.model = Objects.requireNonNull(model);
  }

  public void load() { run(actions::load); }
  public void saveProfile(String name, String bio) {
    run(() -> actions.saveProfile(name, bio));
  }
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
  public void removePhoto() { run(actions::removeAvatar); }
  public void saveConfirmLogout(boolean enabled) {
    run(() -> actions.saveLogoutConfirmation(enabled));
  }

  public void showSettings() { navigator.show("account-settings"); }
  public void showEditProfile() { navigator.show("edit-profile"); }
  public void showProfile() { navigator.show("profile"); }
  public void showChangePassword() { navigator.show("change-password"); }
  public boolean shouldConfirmLogout() { return model.getState().details().confirmLogout(); }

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
