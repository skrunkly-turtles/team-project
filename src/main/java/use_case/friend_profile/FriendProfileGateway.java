package use_case.friend_profile;

/**
 * Fetches only an authenticated friendship's approved public-facing data.
 */
public interface FriendProfileGateway {
    /** Loads the profile of a friend as the viewer is allowed to see it. */
    FriendProfile loadFriend(String viewer, String friendUsername);
}
