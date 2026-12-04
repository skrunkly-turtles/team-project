package use_case.add_friend;

/** Input boundary for the add friend use case. */
public interface AddFriendInputBoundary {
    /** Runs the add friend use case. */
    void execute(AddFriendInputData input);
}
