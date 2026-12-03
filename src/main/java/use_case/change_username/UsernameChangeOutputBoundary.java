package use_case.change_username;

public interface UsernameChangeOutputBoundary {
  void changed(String newUsername);
  void failed(String explanation);
}
