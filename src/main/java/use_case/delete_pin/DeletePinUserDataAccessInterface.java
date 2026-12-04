package use_case.delete_pin;

import models.User;

/** Data access operations needed by the delete pin user use case. */
public interface DeletePinUserDataAccessInterface {
    /** Returns the account with the given username. */
    User get(String username);

    /**
     * Removes the user's pin with the given id and saves.
     *
     * @throws IllegalStateException if the account or the pin no longer exists
     */
    void deletePin(String username, int pinId);
}