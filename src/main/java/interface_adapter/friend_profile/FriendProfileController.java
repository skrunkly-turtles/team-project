package interface_adapter.friend_profile;

import interface_adapter.ViewManagerModel;
import javax.swing.SwingWorker;
import use_case.friend_profile.FriendProfileInputBoundary;

/**
 * Opens friend information in the background, with no change to friend-management use cases.
 */
public final class FriendProfileController {
    private final FriendProfileInputBoundary interactor;
    private final ViewManagerModel navigator;

    /** Creates the controller for the friend profile use case. */
    public FriendProfileController(FriendProfileInputBoundary interactor,
        ViewManagerModel navigator) {
        this.interactor = interactor;
        this.navigator = navigator;
    }

    /** Opens the profile of the given friend. */
    public void viewFriend(String username) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                interactor.viewFriend(username);
                return null;
            }
        }.execute();
    }

    /** Returns to the signed-in user's own profile. */
    public void backToProfile() {
        navigator.show("profile");
    }
}
