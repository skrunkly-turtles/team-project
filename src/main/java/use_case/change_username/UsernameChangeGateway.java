package use_case.change_username;

/**
 * Atomically updates the account identity and references in its own persistence mode.
 */
public interface UsernameChangeGateway {
    /** Renames the account from the previous username to the requested one. */
    void changeUsername(String previous, String requested);
}
