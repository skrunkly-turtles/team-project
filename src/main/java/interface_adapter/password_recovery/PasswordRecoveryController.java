package interface_adapter.password_recovery;

import interface_adapter.ViewManagerModel;
import use_case.password_recovery.PasswordRecoveryInputBoundary;
import use_case.password_recovery.RecoveryRedirectService;

/** Handles recovery requests without tying the use case to Swing or the browser. */
public final class PasswordRecoveryController {
  private final PasswordRecoveryInputBoundary interactor;
  private final ViewManagerModel navigator;
  private final RecoveryRedirectService redirectService;

  public PasswordRecoveryController(PasswordRecoveryInputBoundary interactor,
      ViewManagerModel navigator, RecoveryRedirectService redirectService) {
    this.interactor = interactor;
    this.navigator = navigator;
    this.redirectService = redirectService;
  }

  /** Allocates a one-time localhost callback before requesting Supabase's email. */
  public void requestRecovery(String email) {
    String redirect = redirectService.prepare(email);
    interactor.requestRecovery(email, redirect);
  }

  /** Resets using a callback session already verified by Supabase Auth. */
  public void resetFromSession(String email, String accessToken, String password,
      String confirmation) {
    interactor.resetFromSession(email, accessToken, password, confirmation);
  }

  public void discardSession(String accessToken) {
    interactor.discardSession(accessToken);
  }

  public void showLogin() {
    navigator.show("login");
  }
}
