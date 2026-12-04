package use_case.friend_profile;

/** Output boundary through which the friend profile use case reports its result. */
public interface FriendProfileOutputBoundary {
    /** Presents the friend's profile. */
    void showFriend(FriendProfile friend);

    /** Presents a message explaining why the profile cannot be shown. */
    void showError(String message);
}
