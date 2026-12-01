package data_access.supabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import models.Pin;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/** Live two-account pin visibility/edit/delete check; use dedicated test users only. */
public class SupabasePinsVisibilityTest {
  @Test
  void createdPinBecomesFriendsOnlyAndCannotBeDeletedByOtherUser() {
    String url = System.getenv("SUPABASE_URL");
    String key = System.getenv("SUPABASE_PUBLISHABLE_KEY");
    String aEmail = System.getenv("SUPABASE_TEST_EMAIL");
    String aPass = System.getenv("SUPABASE_TEST_PASSWORD");
    String bEmail = System.getenv("SUPABASE_TEST_EMAIL_B");
    String bPass = System.getenv("SUPABASE_TEST_PASSWORD_B");
    Assumptions.assumeTrue(url != null && key != null && aEmail != null
        && aPass != null && bEmail != null && bPass != null,
        "Live tests require two dedicated test accounts");
    SupabaseHttp http = new SupabaseHttp(new SupabaseConfig(url, key));
    SupabaseAuthClient auth = new SupabaseAuthClient(http);
    var aAuth = auth.signIn(aEmail, aPass);
    var bAuth = auth.signIn(bEmail, bPass);
    SupabaseSession aSession = new SupabaseSession(auth);
    SupabaseSession bSession = new SupabaseSession(auth);
    SupabaseUserDataAccessObject a = new SupabaseUserDataAccessObject(http, aSession);
    SupabaseUserDataAccessObject b = new SupabaseUserDataAccessObject(http, bSession);
    String alice = a.usernameForId(aAuth.userId(), aAuth.accessToken());
    String bob = b.usernameForId(bAuth.userId(), bAuth.accessToken());
    aSession.activate(alice, aAuth);
    bSession.activate(bob, bAuth);

    int pinId = -1;
    String marker = "online-pin-smoke-" + java.util.UUID.randomUUID();
    var coordinate = new models.Coordinate(-79, 43);
    var passage = new models.Passage(new models.Book("Title", "Author", 0), "Selected words", 2);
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
      if (pinId > 0) { a.deletePin(alice, pinId); }
    }
  }
}
