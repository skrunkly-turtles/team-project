package use_case.respond_friend;

import java.util.ArrayList;
import java.util.List;

/**
 * The signed-in user's updated lists after responding to a request.
 */
public record RespondFriendOutputData(String username, String requesterUsername, boolean accepted,
    List<String> friends,
                                      List<String> friendRequests) {
    /**
     * Records the response and the user's updated friends and remaining requests.
     */
    public RespondFriendOutputData(String username, String requesterUsername,
                                   boolean accepted, List<String> friends,
                                       List<String> friendRequests) {
        this.username = username;
        this.requesterUsername = requesterUsername;
        this.accepted = accepted;
        this.friends = new ArrayList<>(friends);
        this.friendRequests = new ArrayList<>(friendRequests);
    }

    /**
     * Returns the signed-in user's username.
     */
    @Override
    public String username() {
        return username;
    }

    /**
     * Returns the username of the user who sent the request.
     */
    @Override
    public String requesterUsername() {
        return requesterUsername;
    }

    /**
     * Returns true if the request was accepted, false if declined.
     */
    @Override
    public boolean accepted() {
        return accepted;
    }

    /**
     * Returns a copy of the user's friends after responding.
     */
    @Override
    public List<String> friends() {
        return new ArrayList<>(friends);
    }

    /**
     * Returns a copy of the user's remaining pending requests.
     */
    @Override
    public List<String> friendRequests() {
        return new ArrayList<>(friendRequests);
    }
}