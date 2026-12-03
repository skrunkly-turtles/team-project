package use_case.password_recovery;

/** Presents non-sensitive password recovery outcomes. */
public interface PasswordRecoveryOutputBoundary {
  void requestSent();

  void passwordChanged();

  void prepareFailView(String message);
}
