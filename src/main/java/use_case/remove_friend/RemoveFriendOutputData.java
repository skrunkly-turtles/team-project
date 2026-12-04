package use_case.remove_friend;

import java.util.List;

/** Output data produced by the remove friend use case. */
public record RemoveFriendOutputData(String username, String friendUsername, List<String> friends) {
}
