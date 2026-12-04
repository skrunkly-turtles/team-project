package use_case.change_username;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import use_case.session.CurrentUserSession;

/** Business-rule tests independent of the database and Swing. */
class UsernameChangeInteractorTest {
  @Test
  void rejectsInvalidUsernameWithoutCallingStorage() {
    Session session = new Session();
    Gateway gateway = new Gateway(session);
    Output output = new Output();
    UsernameChangeInteractor interactor = new UsernameChangeInteractor(session, gateway, output);
    interactor.changeUsername("1wrong");
    assertFalse(gateway.called);
    assertTrue(output.message.contains("3–24"));
  }

  @Test
  void changesUsernameUsingGatewayAndNotifies() {
    Session session = new Session();
    Gateway gateway = new Gateway(session);
    Output output = new Output();
    new UsernameChangeInteractor(session, gateway, output).changeUsername("newname_42");
    assertTrue(gateway.called);
    assertEquals("newname_42", output.changed);
    assertEquals("newname_42", session.getCurrentUsername());
  }

  @Test
  void storageErrorsAreNotShownToUsers() {
    Session session = new Session();
    Gateway gateway = new Gateway(session);
    gateway.fail = true;
    Output output = new Output();
    new UsernameChangeInteractor(session, gateway, output).changeUsername("takenuser");
    assertTrue(output.message.contains("already be taken"));
    assertFalse(output.message.contains("secret"));
  }

  private static final class Session implements CurrentUserSession {
    String username = "oldname";

    @Override public void signIn(String name) {
      username = name;
    }

    @Override public void signOut() {
      username = null;
    }

    @Override public String getCurrentUsername() {
      return username;
    }
  }

  private static final class Gateway implements UsernameChangeGateway {
    final Session session;
    boolean called;
    boolean fail;

    Gateway(Session session) {
      this.session = session;
    }

    @Override public void changeUsername(String oldName, String newName) {
      called = true;
      if (fail) {
        throw new IllegalStateException("secret internal error");
      }
      session.signIn(newName);
    }
  }

  private static final class Output implements UsernameChangeOutputBoundary {
    String changed;
    String message = "";

    @Override public void changed(String name) {
      changed = name;
    }

    @Override public void failed(String message) {
      this.message = message;
    }
  }
}
