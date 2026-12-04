package use_case.password_recovery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Business-rule tests requiring no live Supabase credentials. */
class PasswordRecoveryInteractorTest {
  @Test
  void requestRejectsInvalidEmail() {
    FakeGateway gateway = new FakeGateway();
    SpyPresenter presenter = new SpyPresenter();
    new PasswordRecoveryInteractor(gateway, presenter).requestRecovery("invalid", "redirect");
    assertFalse(gateway.requested);
    assertEquals("Enter a valid email address.", presenter.message);
  }

  @Test
  void requestUsesNormalizedEmail() {
    FakeGateway gateway = new FakeGateway();
    SpyPresenter presenter = new SpyPresenter();
    new PasswordRecoveryInteractor(gateway, presenter)
        .requestRecovery(" USER@Example.com ", "redirect");
    assertEquals("user@example.com", gateway.email);
    assertTrue(presenter.sent);
  }

  @Test
  void requestHidesRemoteFailure() {
    FakeGateway gateway = new FakeGateway();
    gateway.fail = true;
    SpyPresenter presenter = new SpyPresenter();
    new PasswordRecoveryInteractor(gateway, presenter)
        .requestRecovery("user@example.com", "redirect");
    assertEquals("Could not request recovery now. Try again later.", presenter.message);
  }

  @Test
  void sessionRequiresAccessToken() {
    FakeGateway gateway = new FakeGateway();
    SpyPresenter presenter = new SpyPresenter();
    new PasswordRecoveryInteractor(gateway, presenter).resetFromSession(
        "user@example.com", "", "newpassword99", "newpassword99");
    assertFalse(gateway.reset);
    assertTrue(presenter.message.contains("missing"));
  }

  @Test
  void sessionRejectsShortPassword() {
    FakeGateway gateway = new FakeGateway();
    SpyPresenter presenter = new SpyPresenter();
    new PasswordRecoveryInteractor(gateway, presenter).resetFromSession(
        "user@example.com", "jwt", "short", "short");
    assertFalse(gateway.reset);
    assertTrue(presenter.message.contains("8 characters"));
  }

  @Test
  void sessionRejectsMismatch() {
    FakeGateway gateway = new FakeGateway();
    SpyPresenter presenter = new SpyPresenter();
    new PasswordRecoveryInteractor(gateway, presenter).resetFromSession(
        "user@example.com", "jwt", "abcdefgh", "abcdefghi");
    assertFalse(gateway.reset);
    assertTrue(presenter.message.contains("do not match"));
  }

  @Test
  void verifiedSessionResetsWithoutOldPassword() {
    FakeGateway gateway = new FakeGateway();
    SpyPresenter presenter = new SpyPresenter();
    new PasswordRecoveryInteractor(gateway, presenter).resetFromSession(
        " USER@Example.com ", "verified-jwt", "newpassword99", "newpassword99");
    assertTrue(gateway.reset);
    assertEquals("user@example.com", gateway.email);
    assertEquals("verified-jwt", gateway.token);
    assertTrue(presenter.changed);
  }

  @Test
  void sessionHidesRemoteFailure() {
    FakeGateway gateway = new FakeGateway();
    gateway.fail = true;
    SpyPresenter presenter = new SpyPresenter();
    new PasswordRecoveryInteractor(gateway, presenter).resetFromSession(
        "user@example.com", "jwt", "newpassword99", "newpassword99");
    assertFalse(presenter.changed);
    assertTrue(presenter.message.contains("Could not change"));
    assertFalse(presenter.message.contains("secret"));
  }

  @Test
  void discardSkipsBlankTokenAndAttemptsValidToken() {
    FakeGateway gateway = new FakeGateway();
    PasswordRecoveryInteractor interactor = new PasswordRecoveryInteractor(
        gateway, new SpyPresenter());
    interactor.discardSession(" ");
    assertFalse(gateway.discarded);
    interactor.discardSession("jwt");
    assertTrue(gateway.discarded);
  }

  private static final class FakeGateway implements PasswordRecoveryGateway {
    boolean requested;
    boolean reset;
    boolean fail;
    boolean discarded;
    String email;
    String token;

    @Override
    public void requestRecovery(String email, String redirect) {
      if (fail) {
        throw new IllegalStateException("secret remote failure");
      }
      this.email = email;
      requested = true;
    }

    @Override
    public void resetFromSession(String email, String token, String password) {
      if (fail) {
        throw new IllegalStateException("secret remote failure");
      }
      this.email = email;
      this.token = token;
      reset = true;
    }

    @Override
    public void discardSession(String token) {
      discarded = true;
    }
  }

  private static final class SpyPresenter implements PasswordRecoveryOutputBoundary {
    String message = "";
    boolean changed;
    boolean sent;

    @Override
    public void requestSent() {
      sent = true;
    }

    @Override
    public void passwordChanged() {
      changed = true;
    }

    @Override
    public void prepareFailView(String message) {
      this.message = message;
    }
  }
}
