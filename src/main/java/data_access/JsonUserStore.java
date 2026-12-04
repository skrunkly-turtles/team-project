package data_access;

import java.util.ArrayList;
import java.util.List;
import models.Pin;
import models.User;

/**
 * Adapter delegating the shared storage contract to the existing JSON DAO.
 */
public final class JsonUserStore implements UserStore {
    private final JsonUserDataAccessObject dao;

    /**
     * Keeps the original JSON storage implementation intact.
     */
    public JsonUserStore(JsonUserDataAccessObject dao) {
        this.dao = dao;
    }

    @Override
    public boolean existsByName(String username) {
        return dao.existsByName(username);
    }

    @Override
    public User get(String username) {
        return dao.get(username);
    }

    @Override
    public void save(User user) {
        dao.save(user);
    }

    @Override
    public void updatePasswordHash(String username, String encodedHash) {
        dao.updatePasswordHash(username, encodedHash);
    }

    @Override
    public void sendFriendRequest(String username, String friendUsername) {
        dao.sendFriendRequest(username, friendUsername);
    }

    @Override
    public void acceptFriendRequest(String username, String requesterUsername) {
        dao.acceptFriendRequest(username, requesterUsername);
    }

    @Override
    public void declineFriendRequest(String username, String requesterUsername) {
        dao.declineFriendRequest(username, requesterUsername);
    }

    @Override
    public void removeFriend(String username, String friendUsername) {
        dao.removeFriend(username, friendUsername);
    }

    @Override
    public List<User> getAll() {
        return dao.getAll();
    }

    @Override
    public void updatePins(String username, List<Pin> pins) {
        dao.updatePins(username, pins);
    }

    /**
     * Delegates atomic ID assignment and creation to the JSON DAO.
     */
    @Override
    public int addPin(String username, Pin pin) {
        return dao.addPin(username, pin);
    }

    @Override
    public void savePin(String username, Pin pin) {
        if (pin == null) {
            throw new IllegalArgumentException("Pin is required");
        }
        User user = dao.get(username);
        if (user == null) {
            throw new IllegalStateException("Account does not exist");
        }
        List<Pin> pins = new ArrayList<>(user.getPins());
        if (!username.equals(pin.getOwner())) {
            throw new IllegalStateException("Cannot save another user's pin");
        }
        for (Pin existing : pins) {
            if (existing.getId() == pin.getId()) {
                throw new IllegalStateException("Pin ID already exists");
            }
        }
        pins.add(pin);
        dao.updatePins(username, pins);
    }

    @Override
    public void updatePin(String username, Pin pin) {
        dao.updatePin(username, pin);
    }

    @Override
    public void deletePin(String username, int pinId) {
        dao.deletePin(username, pinId);
    }

    @Override
    public void updateVisibility(String username, boolean visible) {
        dao.updateVisibility(username, visible);
    }
}
