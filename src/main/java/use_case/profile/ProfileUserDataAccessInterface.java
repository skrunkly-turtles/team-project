package use_case.profile;

import entity.User;

/**
 * Narrow account-existence check needed for profile display.
 */
public interface ProfileUserDataAccessInterface {
    /**
     * Returns whether a registered account still exists.
     */
    boolean existsByName(String username);

    /** Returns the account with the given username. */
    User get(String username);
}
