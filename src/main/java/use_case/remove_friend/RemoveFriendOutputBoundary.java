package use_case.remove_friend;

/** Output boundary through which the remove friend use case reports its result. */
public interface RemoveFriendOutputBoundary {

    /** Presents the successful remove friend result. */
    void prepareSuccessView(RemoveFriendOutputData output, String message);

    /** Presents the remove friend failure message. */
    void prepareFailureView(String message);

}
