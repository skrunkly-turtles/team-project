package use_case.change_username;

/** Output boundary through which the username change use case reports its result. */
public interface UsernameChangeOutputBoundary {
    /** Presents the new username after a successful change. */
    void changed(String newUsername);

    /** Presents a message explaining why the change failed. */
    void failed(String explanation);
}
