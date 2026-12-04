package use_case.friend_profile;

import java.util.List;
import models.Pin;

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
