package interface_adapter.friend_profile;

import interface_adapter.ViewModel;
import use_case.friend_profile.FriendProfile;

/**
 * Read-only friend profile state; null when no friend is selected.
 */
public final class FriendProfileViewModel extends ViewModel<FriendProfile> {
    /** Creates the view model for the friend profile view. */
    public FriendProfileViewModel() {
        super(null);
    }
}
