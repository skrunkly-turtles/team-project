package interface_adapter.home;

/**
 * The authenticated username displayed by the temporary home screen.
 */
public record HomeState(String username) {
    /**
     * Stores the username (null when no one is logged in).
     */
    public HomeState {
    }

    /**
     * Returns the current username or null.
     */
    @Override
    public String username() {
        return username;
    }
}
