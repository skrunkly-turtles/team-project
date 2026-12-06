package use_case.add_friend;

/**
 * The non-sensitive result of a successfully sent friend request.
 */
public record AddFriendOutputData(String username, String friendUsername) {
    /**
     * Records which user sent a request to which other user.
     */
    public AddFriendOutputData {
    }

    /**
     * Returns the username of the user who sent the request.
     */
    @Override
    public String username() {
        return username;
    }

    /**
     * Returns the username of the user who received the request.
     */
    @Override
    public String friendUsername() {
        return friendUsername;
    }
}