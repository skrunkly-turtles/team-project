package use_case.account_settings;

/** The operations available from account settings and edit-profile screens. */
public interface AccountSettingsInputBoundary {
  void load();
  void saveProfile(String displayName, String bio);
  void saveAvatar(byte[] imageBytes);
  void removeAvatar();
  void saveLogoutConfirmation(boolean enabled);
}
