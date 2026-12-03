package use_case.account_settings;

/** Non-sensitive data and status provided to the UI. */
public interface AccountSettingsOutputBoundary {
  void present(AccountSettings settings, String message);
  void error(String message);
}
