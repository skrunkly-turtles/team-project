package use_case.remove_friend;

import entity.User;

/** Data access operations needed by the remove friend use case. */
public interface RemoveFriendDataAccessInterface {
    /** Returns whether an account with the given username exists. */
    boolean existsByName(String username);

    /** Returns the account with the given username. */
    User get(String username);

        /**
     * Removes the connection between one user and another in a single operation.
     *
     * @throws IllegalStateException if either account is missing or they are not friends,
     */
    void removeFriend(String username, String friendUsername);
}
