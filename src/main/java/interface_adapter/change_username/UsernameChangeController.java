package interface_adapter.change_username;

import interface_adapter.ViewManagerModel;
import javax.swing.SwingWorker;
import use_case.change_username.UsernameChangeInputBoundary;

/** Controller that passes username change requests from the view to the use case. */
public final class UsernameChangeController {
    private final UsernameChangeInputBoundary interactor;
    private final ViewManagerModel navigator;

    /** Creates the controller for the username change use case. */
    public UsernameChangeController(UsernameChangeInputBoundary interactor,
                                    ViewManagerModel navigator) {
        this.interactor = interactor;
        this.navigator = navigator;
    }

    /** Requests a change to the given username. */
    public void changeUsername(String value) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                interactor.changeUsername(value);
                return null;
            }
        }.execute();
    }

    /** Returns to the account settings screen. */
    public void backToSettings() {
        navigator.show("account-settings");
    }

    /** Opens the change username screen. */
    public void open() {
        navigator.show("change-username");
    }
}
