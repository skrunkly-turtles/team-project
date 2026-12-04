package use_case.friend_profile;

/** Input boundary for the friend profile use case. */
public interface FriendProfileInputBoundary {
    /** Loads and presents the profile of the given friend. */
    void viewFriend(String friendUsername);
}
