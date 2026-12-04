package use_case.respond_friend;

/**
 * Identifies a pending request and whether the signed-in user accepts it.
 */
public record RespondFriendInputData(String requesterUsername, boolean accept) {
    /**
     * Creates a response without including an untrusted responding username.
     */
    public RespondFriendInputData {
    }

    /**
     * Returns the username of the user who sent the request.
     */
    @Override
    public String requesterUsername() {
        return requesterUsername;
    }

    /**
     * Returns true to accept the request, false to decline it.
     */
    @Override
    public boolean accept() {
        return accept;
    }
}