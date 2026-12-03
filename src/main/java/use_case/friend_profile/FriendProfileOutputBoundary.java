package use_case.friend_profile;

public interface FriendProfileOutputBoundary {
  void showFriend(FriendProfile friend);
  void showError(String message);
}
