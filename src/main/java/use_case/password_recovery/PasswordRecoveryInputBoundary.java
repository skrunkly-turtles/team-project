package use_case.password_recovery;

/** Public input boundary for unauthenticated account recovery. */
public interface PasswordRecoveryInputBoundary {
  void requestRecovery(String email, String redirectUrl);

  void resetFromSession(String email, String accessToken, String password,
      String confirmation);

  void discardSession(String accessToken);
}
