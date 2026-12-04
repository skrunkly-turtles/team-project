package interface_adapter.friend_profile;

import interface_adapter.ViewManagerModel;
import java.awt.GraphicsEnvironment;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import use_case.friend_profile.FriendProfile;
import use_case.friend_profile.FriendProfileOutputBoundary;
import use_case.session.CurrentUserSession;

/**
 * Updates friend-profile screen only on the Swing event thread.
 */
public final class FriendProfilePresenter implements FriendProfileOutputBoundary {
    private final FriendProfileViewModel model;
    private final ViewManagerModel navigator;
    private final CurrentUserSession session;

    /** Creates the presenter that updates the friend profile view model. */
    public FriendProfilePresenter(FriendProfileViewModel model, ViewManagerModel navigator,
                                  CurrentUserSession session) {
        this.model = model;
        this.navigator = navigator;
        this.session = session;
    }

    @Override
    public void showFriend(FriendProfile friend) {
        String viewer = session.getCurrentUsername();
        SwingUtilities.invokeLater(() -> {
            if (viewer != null && viewer.equals(session.getCurrentUsername())) {
                model.setState(friend);
                navigator.show("friend-profile");
            }
        });
    }

    @Override
    public void showError(String message) {
        SwingUtilities.invokeLater(() -> {
            if (!GraphicsEnvironment.isHeadless()) {
                javax.swing.JOptionPane.showMessageDialog(null, message,
                        "Friend profile", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
}
