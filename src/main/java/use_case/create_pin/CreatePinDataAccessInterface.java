package use_case.create_pin;

import models.Pin;
import models.User;

/**
 * Atomic storage operations needed to create a pin.
 */
public interface CreatePinDataAccessInterface {
    /**
     * Returns the current account, or null if it no longer exists.
     */
    User get(String username);

    /**
     * Assigns an available owner-scoped ID and appends the pin atomically.
     * The supplied pin's ID is ignored; existing pins and account fields are preserved.
     *
     * @return assigned pin ID
     * @throws IllegalStateException when the account is missing or saving fails
     */
    int addPin(String username, Pin pin);
}
