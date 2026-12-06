package data_access.supabase.online;

import data_access.supabase.SupabaseAuthClient;
import data_access.supabase.SupabaseSession;
import use_case.change_password.ChangePasswordInputBoundary;
import use_case.change_password.ChangePasswordInputData;
import use_case.change_password.ChangePasswordOutputBoundary;
import use_case.change_password.ChangePasswordOutputData;

/**
 * Requires the current password and updates credentials in Supabase Auth.
 */
public final class OnlineChangePasswordInteractor implements ChangePasswordInputBoundary {
    private final SupabaseAuthClient auth;
    private final SupabaseSession session;
    private final ChangePasswordOutputBoundary presenter;

    /** Creates the interactor for the online change password use case. */
    public OnlineChangePasswordInteractor(SupabaseAuthClient auth, SupabaseSession session,
                                          ChangePasswordOutputBoundary presenter) {
        this.auth = auth;
        this.session = session;
        this.presenter = presenter;
    }

    @Override
    public void execute(ChangePasswordInputData input) {
        String username = session.getCurrentUsername();
        if (username == null) {
            presenter.prepareFailView("Please sign in first.");
        } else if (input.currentPassword() == null
                || input.newPassword() == null || input.newPassword().length() < 8) {
            presenter.prepareFailView(
                "Enter your current password and a new password of 8+ characters.");
        } else if (!input.newPassword().equals(input.repeatedPassword())) {
            presenter.prepareFailView("New passwords do not match.");
        } else if (input.newPassword().equals(input.currentPassword())) {
            presenter.prepareFailView("New password must differ from the old password.");
        } else {
            OnlineUi.background(() -> {
                try {
                    String email = session.email();
                    // Verify the old password; do not trust only a locally cached login.
                    var validated = auth.signIn(email, input.currentPassword());
                    auth.changePassword(validated.accessToken(), input.newPassword());
                    // Obtain a fresh session for subsequent online calls.
                    var renewed = auth.signIn(email, input.newPassword());
                    session.activate(username, renewed);
                    OnlineUi.present(() -> presenter.prepareSuccessView(
                            new ChangePasswordOutputData(username)));
                } catch (RuntimeException exception) {
                    OnlineUi.present(() -> presenter.prepareFailView(
                            "Could not change password. Check the old password and connection."));
                }
            });
        }
    }
}
