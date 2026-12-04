package use_case.account_settings;

/**
 * The operations available from account settings and edit-profile screens.
 */
public interface AccountSettingsInputBoundary {
    /** Loads the signed-in user's settings and presents them. */
    void load();

    /** Saves the display name and bio. */
    void saveProfile(String displayName, String bio);

    /** Saves the given image bytes as the avatar. */
    void saveAvatar(byte[] imageBytes);

    /** Removes the avatar. */
    void removeAvatar();

    /** Saves whether logging out asks for confirmation. */
    void saveLogoutConfirmation(boolean enabled);
}
