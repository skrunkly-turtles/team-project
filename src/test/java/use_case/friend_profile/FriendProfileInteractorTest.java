package use_case.friend_profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.User;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.profile.ProfileUserDataAccessInterface;
import use_case.session.CurrentUserSession;

/** Authorized friend can view public profile; nonfriends cannot trigger a gateway read. */
class FriendProfileInteractorTest {
  @Test
  void opensApprovedFriend() {
    Session session = new Session();
    FriendDb db = new FriendDb();
    Result out = new Result();
    new FriendProfileInteractor(session, db, db, out).viewFriend("alex");
    assertEquals("alex", out.profile.username());
  }

  @Test
  void rejectsNonfriendWithoutReadingProfile() {
    Session session = new Session();
    FriendDb db = new FriendDb();
    Result out = new Result();
    new FriendProfileInteractor(session, db, db, out).viewFriend("stranger");
    assertNull(out.profile);
    assertTrue(out.message.contains("no longer"));
    assertEquals(0, db.friendGatewayCalls);
  }

  private static final class Session implements CurrentUserSession {
    @Override public void signIn(String name) {}

    @Override public void signOut() {}

    @Override public String getCurrentUsername() {
      return "me";
    }
  }

  private static final class FriendDb implements ProfileUserDataAccessInterface,
      FriendProfileGateway {
    int friendGatewayCalls;

    @Override public boolean existsByName(String name) {
      return true;
    }

    @Override public User get(String name) {
      return new User(name, "hash", new ArrayList<>(),
          new ArrayList<>(name.equals("me") ? List.of("alex") : List.of()));
    }

    @Override public FriendProfile loadFriend(String viewer, String friendUsername) {
      friendGatewayCalls++;
      return new FriendProfile(friendUsername, "Alex", "Reads poetry", "", List.of());
    }
  }

  private static final class Result implements FriendProfileOutputBoundary {
    FriendProfile profile;
    String message = "";

    @Override public void showFriend(FriendProfile item) {
      profile = item;
    }

    @Override public void showError(String error) {
      message = error;
    }
  }
}
