package data_access;

import java.util.ArrayList;
import java.util.Objects;
import models.User;
import use_case.account_settings.AccountSettings;
import use_case.account_settings.AccountSettingsGateway;
import use_case.friend_profile.FriendProfile;
import use_case.friend_profile.FriendProfileGateway;
import use_case.profile.ProfileUserDataAccessInterface;

/**
 * Reuses existing local account data without modifying friend or pin controllers.
 */
public final class JsonFriendProfileGateway implements FriendProfileGateway {
    private final ProfileUserDataAccessInterface users;
    private final AccountSettingsGateway settings;

    /** Creates the gateway for the JSON friend profile feature. */
    public JsonFriendProfileGateway(ProfileUserDataAccessInterface users,
                                    AccountSettingsGateway settings) {
        this.users = Objects.requireNonNull(users);
        this.settings = Objects.requireNonNull(settings);
    }

    @Override
    public FriendProfile loadFriend(String viewer, String friend) {
        User current = users.get(viewer);
        User target = users.get(friend);
        if (current == null || target == null || !current.getFriends().contains(friend)) {
            throw new IllegalStateException("Not an approved friendship");
        }
        AccountSettings publicDetails = settings.load(friend);
        // Current model offers Public and Friends-only pins; both are accessible to friends.
        return new FriendProfile(friend, publicDetails.displayName(), publicDetails.bio(),
                publicDetails.avatarPng(), new ArrayList<>(target.getPins()));
    }
}
