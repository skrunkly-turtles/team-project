package interface_adapter.change_username;

import javax.swing.SwingUtilities;
import use_case.change_username.UsernameChangeOutputBoundary;

/** Presenter that turns the username change result into view state. */
public final class UsernameChangePresenter implements UsernameChangeOutputBoundary {
    private final UsernameChangeViewModel model;

    /** Creates the presenter that updates the username change view model. */
    public UsernameChangePresenter(UsernameChangeViewModel model) {
        this.model = model;
    }

    @Override
    public void changed(String username) {
        SwingUtilities.invokeLater(() -> model.setState(new UsernameChangeState(
                "Username changed to @" + username, true)));
    }

    @Override
    public void failed(String message) {
        SwingUtilities.invokeLater(() -> model.setState(new UsernameChangeState(message, false)));
    }
}
