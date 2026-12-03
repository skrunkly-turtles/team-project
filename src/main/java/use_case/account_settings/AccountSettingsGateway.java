package use_case.account_settings;

/** Persistence boundary used by both local JSON and Supabase adapters. */
public interface AccountSettingsGateway {
  AccountSettings load(String username);
  void save(String username, AccountSettings settings);
}
