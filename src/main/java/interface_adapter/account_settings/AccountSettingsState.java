package interface_adapter.account_settings;

import use_case.account_settings.AccountSettings;

/** Account-only UI data; no passwords or Supabase credentials. */
public record AccountSettingsState(AccountSettings details, String message) {
  public AccountSettingsState {
    details = details == null ? AccountSettings.defaults() : details;
    message = message == null ? "" : message;
  }
}
