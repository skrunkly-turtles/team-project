package use_case.account_settings;

/** Account-only profile data. Usernames, friends and pins remain in their existing stores. */
public record AccountSettings(String displayName, String bio, String avatarPng,
                              boolean confirmLogout) {
  public AccountSettings {
    displayName = displayName == null ? "" : displayName;
    bio = bio == null ? "" : bio;
    avatarPng = avatarPng == null ? "" : avatarPng;
  }

  public static AccountSettings defaults() {
    return new AccountSettings("", "", "", true);
  }

  public AccountSettings withProfile(String name, String about) {
    return new AccountSettings(name, about, avatarPng, confirmLogout);
  }

  public AccountSettings withAvatar(String image) {
    return new AccountSettings(displayName, bio, image, confirmLogout);
  }

  public AccountSettings withLogoutConfirmation(boolean enabled) {
    return new AccountSettings(displayName, bio, avatarPng, enabled);
  }
}
