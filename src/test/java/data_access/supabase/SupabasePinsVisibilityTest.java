package data_access.supabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Pin;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/** Live two-account pin visibility/edit/delete check; use dedicated test users only. */
public class SupabasePinsVisibilityTest {
  @Test
  void createdPinBecomesFriendsOnlyAndCannotBeDeletedByOtherUser() {
    String url = System.getenv("SUPABASE_URL");
    String key = System.getenv("SUPABASE_PUBLISHABLE_KEY");
    String emailA = System.getenv("SUPABASE_TEST_EMAIL");
    String passA = System.getenv("SUPABASE_TEST_PASSWORD");
    String emailB = System.getenv("SUPABASE_TEST_EMAIL_B");
    String passB = System.getenv("SUPABASE_TEST_PASSWORD_B");
    Assumptions.assumeTrue(url != null && key != null && emailA != null
        && passA != null && emailB != null && passB != null,
        "Live tests require two dedicated test accounts");
    SupabaseHttp http = new SupabaseHttp(new SupabaseConfig(url, key));
    SupabaseAuthClient auth = new SupabaseAuthClient(http);
    var authA = auth.signIn(emailA, passA);
    var authB = auth.signIn(emailB, passB);
    SupabaseSession sessionA = new SupabaseSession(auth);
    SupabaseSession sessionB = new SupabaseSession(auth);
    SupabaseUserDataAccessObject a = new SupabaseUserDataAccessObject(http, sessionA);
    SupabaseUserDataAccessObject b = new SupabaseUserDataAccessObject(http, sessionB);
    String alice = a.usernameForId(authA.userId(), authA.accessToken());
    String bob = b.usernameForId(authB.userId(), authB.accessToken());
    sessionA.activate(alice, authA);
    sessionB.activate(bob, authB);

    int pinId = -1;
    String marker = "online-pin-smoke-" + java.util.UUID.randomUUID();
    var coordinate = new entity.Coordinate(-79, 43);
    var passage = new entity.Passage(new entity.Book("Title", "Author", 0), "Selected words", 2);
    try {
      pinId = a.addPin(alice, new Pin(0, alice, coordinate, passage, marker + " public", true));
      assertTrue(b.get(alice).getPins().stream()
          .anyMatch(pin -> pin.getDescription().equals(marker + " public")));
      a.updatePin(alice, new Pin(pinId, alice, coordinate, passage, marker + " friends", false));
      assertTrue(a.get(alice).getPins().stream()
          .anyMatch(pin -> pin.getDescription().equals(marker + " friends")));
      boolean friends = a.get(alice).getFriends().contains(bob);
      assertEquals(friends, b.get(alice).getPins().stream()
          .anyMatch(pin -> pin.getDescription().equals(marker + " friends")));
      int assignedId = pinId;
      assertThrows(IllegalStateException.class, () -> b.deletePin(alice, assignedId));
      assertTrue(a.get(alice).getPins().stream()
          .anyMatch(pin -> pin.getDescription().equals(marker + " friends")));
    } finally {
      if (pinId > 0) {
        a.deletePin(alice, pinId);
      }
    }
  }
}
