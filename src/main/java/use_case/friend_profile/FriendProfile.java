package use_case.friend_profile;

import entity.Pin;
import java.util.List;

/**
 * Public-to-friends information, never account security preferences or credentials.
 */
public record FriendProfile(String username, String displayName, String bio,
                            String avatarPng, List<Pin> sharedPins) {
    /** Replaces missing values with empty ones. */
    public FriendProfile {
        sharedPins = List.copyOf(sharedPins);
    }
}
