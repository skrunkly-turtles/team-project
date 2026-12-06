package use_case.account_settings;

/**
 * Persistence boundary used by both local JSON and Supabase adapters.
 */
public interface AccountSettingsGateway {
    /** Loads the settings stored for the given user. */
    AccountSettings load(String username);

    /** Stores the settings for the given user. */
    void save(String username, AccountSettings settings);
}
