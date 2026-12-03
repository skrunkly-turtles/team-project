package use_case.friend_profile;

/** Fetches only an authenticated friendship's approved public-facing data. */
public interface FriendProfileGateway {
  FriendProfile loadFriend(String viewer, String friendUsername);
}
