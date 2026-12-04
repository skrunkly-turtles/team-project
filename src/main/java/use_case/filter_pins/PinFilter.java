package use_case.filter_pins;

import entity.Pin.PinData;
import java.util.List;
import java.util.Set;

/**
 * Narrows already-authorized pins without granting access to additional pins.
 */
public enum PinFilter {
    ALL("All accessible pins"), OWN("My pins"), FRIENDS("Friends' pins"), PUBLIC("Public pins");

    private final String label;

    /**
     * Supplies the label shown in the sidebar.
     */
    PinFilter(String label) {
        this.label = label;
    }

    /**
     * Filters authorized data; public pins can also belong to the user or a friend.
     */
    public List<PinData> select(List<PinData> accessible, String username, Set<String> friends) {
        if (username == null) {
            return List.of();
        }
        return accessible.stream().filter(pin -> matches(pin, username, friends)).toList();
    }

    private boolean matches(PinData pin, String username, Set<String> friends) {
        switch (this) {
            case ALL:
                return true;
            case OWN:
                return username.equals(pin.owner());
            case FRIENDS:
                return !username.equals(pin.owner()) && friends.contains(pin.owner());
            default:
                return pin.visible();
        }
    }

    /**
     * Returns a human-readable selection label.
     */
    @Override
    public String toString() {
        return label;
    }
}
