package use_case.account_settings;

/**
 * Account-only profile data. Usernames, friends and pins remain in their existing stores.
 */
public record AccountSettings(String displayName, String bio, String avatarPng,
                              boolean confirmLogout) {
    /** Replaces missing text values with empty strings. */
    public AccountSettings {
        displayName = displayName == null ? "" : displayName;
        bio = bio == null ? "" : bio;
        avatarPng = avatarPng == null ? "" : avatarPng;
    }

    /** Returns the settings of a new account: empty profile, with logout confirmation on. */
    public static AccountSettings defaults() {
        return new AccountSettings("", "", "", true);
    }

    /** Returns a copy with the given display name and bio. */
    public AccountSettings withProfile(String name, String about) {
        return new AccountSettings(name, about, avatarPng, confirmLogout);
    }

    /** Returns a copy with the given encoded avatar. */
    public AccountSettings withAvatar(String image) {
        return new AccountSettings(displayName, bio, image, confirmLogout);
    }

    /** Returns a copy with the logout confirmation turned on or off. */
    public AccountSettings withLogoutConfirmation(boolean enabled) {
        return new AccountSettings(displayName, bio, avatarPng, enabled);
    }
}
