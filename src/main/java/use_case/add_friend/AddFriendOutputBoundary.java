package use_case.add_friend;

/** Output boundary through which the add friend use case reports its result. */
public interface AddFriendOutputBoundary {
    /** Presents the successful add friend result. */
    void prepareSuccessView(AddFriendOutputData output, String message);

    /** Presents the add friend failure message. */
    void prepareFailureView(String message);
}
