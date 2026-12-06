package use_case.remove_friend;

/** Input boundary for the remove friend use case. */
public interface RemoveFriendInputBoundary {
    /** Runs the remove friend use case. */
    void execute(RemoveFriendInputData input);
}
