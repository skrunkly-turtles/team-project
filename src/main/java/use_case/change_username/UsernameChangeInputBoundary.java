package use_case.change_username;

/** Input boundary for the username change use case. */
public interface UsernameChangeInputBoundary {
    /** Changes the signed-in user's username to the requested one. */
    void changeUsername(String requested);
}
