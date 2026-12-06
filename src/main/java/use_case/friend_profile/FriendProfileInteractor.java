package use_case.friend_profile;

import entity.User;
import java.util.Objects;
import use_case.profile.ProfileUserDataAccessInterface;
import use_case.session.CurrentUserSession;

/**
 * Enforces the current friend relationship before revealing another profile.
 */
public final class FriendProfileInteractor implements FriendProfileInputBoundary {
    private final CurrentUserSession session;
    private final ProfileUserDataAccessInterface accounts;
    private final FriendProfileGateway gateway;
    private final FriendProfileOutputBoundary output;

    /** Creates the interactor for the friend profile use case. */
    public FriendProfileInteractor(CurrentUserSession session,
                                   ProfileUserDataAccessInterface accounts,
                                       FriendProfileGateway gateway,
                                   FriendProfileOutputBoundary output) {
        this.session = Objects.requireNonNull(session);
        this.accounts = Objects.requireNonNull(accounts);
        this.gateway = Objects.requireNonNull(gateway);
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public void viewFriend(String friendUsername) {
        String viewer = session.getCurrentUsername();
        if (viewer == null || friendUsername == null || friendUsername.isBlank()
                || viewer.equals(friendUsername)) {
            output.showError("Choose one of your friends to view their profile.");
            return;
        }
        try {
            User current = accounts.get(viewer);
            if (current == null || !current.getFriends().contains(friendUsername)) {
                output.showError("This account is no longer in your friends list.");
                return;
            }
            FriendProfile profile = gateway.loadFriend(viewer, friendUsername);
            if (viewer.equals(session.getCurrentUsername())) {
                output.showFriend(profile);
            }
        } catch (RuntimeException exception) {
            if (viewer.equals(session.getCurrentUsername())) {
                output.showError("Could not open this friend's profile right now.");
            }
        }
    }
}
