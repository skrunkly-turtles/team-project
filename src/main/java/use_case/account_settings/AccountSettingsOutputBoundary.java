package use_case.account_settings;

/**
 * Non-sensitive data and status provided to the UI.
 */
public interface AccountSettingsOutputBoundary {
    /** Presents the settings together with a message. */
    void present(AccountSettings settings, String message);

    /** Presents an error message. */
    void error(String message);
}
