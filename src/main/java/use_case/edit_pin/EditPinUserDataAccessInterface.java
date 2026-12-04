package use_case.edit_pin;

import entity.Pin;
import entity.User;

/** Data access operations needed by the edit pin user use case. */
public interface EditPinUserDataAccessInterface {
    /** Returns the account with the given username. */
    User get(String username);

    /**
     * Replaces the user's pin that has the same id as the given pin, and saves.
     *
     * @throws IllegalStateException if the account or the pin no longer exists
     */
    void updatePin(String username, Pin pin);
}