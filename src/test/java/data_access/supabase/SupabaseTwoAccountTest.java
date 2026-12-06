package data_access.supabase;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/** Optional live test; use ONLY dedicated throwaway accounts because it changes friendships. */
public class SupabaseTwoAccountTest {
  @Test
  void friendRequestAcrossTwoAccounts() {
    String url = System.getenv("SUPABASE_URL");
    String key = System.getenv("SUPABASE_PUBLISHABLE_KEY");
    String emailA = System.getenv("SUPABASE_TEST_EMAIL");
    String passwordA = System.getenv("SUPABASE_TEST_PASSWORD");
    String emailB = System.getenv("SUPABASE_TEST_EMAIL_B");
    String passwordB = System.getenv("SUPABASE_TEST_PASSWORD_B");
    Assumptions.assumeTrue(url != null && key != null && emailA != null
        && passwordA != null && emailB != null && passwordB != null,
        "Skip live integration test without two explicit TEST accounts");

    SupabaseHttp http = new SupabaseHttp(new SupabaseConfig(url, key));
    SupabaseAuthClient auth = new SupabaseAuthClient(http);
    var credentialsA = auth.signIn(emailA, passwordA);
    var credentialsB = auth.signIn(emailB, passwordB);
    SupabaseSession sessionA = new SupabaseSession(auth);
    SupabaseSession sessionB = new SupabaseSession(auth);
    SupabaseUserDataAccessObject aliceDao = new SupabaseUserDataAccessObject(http, sessionA);
    SupabaseUserDataAccessObject bobDao = new SupabaseUserDataAccessObject(http, sessionB);
    String alice = aliceDao.usernameForId(credentialsA.userId(), credentialsA.accessToken());
    String bob = bobDao.usernameForId(credentialsB.userId(), credentialsB.accessToken());
    sessionA.activate(alice, credentialsA);
    sessionB.activate(bob, credentialsB);

    // Idempotent after first run; do not modify real teammates' accounts.
    if (!aliceDao.get(alice).getFriends().contains(bob)) {
      if (!bobDao.get(bob).getFriendRequests().contains(alice)) {
        aliceDao.sendFriendRequest(alice, bob);
      }
      assertTrue(bobDao.get(bob).getFriendRequests().contains(alice));
      bobDao.acceptFriendRequest(alice);
    }
    assertTrue(aliceDao.get(alice).getFriends().contains(bob));
    assertTrue(bobDao.get(bob).getFriends().contains(alice));
    aliceDao.removeFriend(bob);
    assertFalse(aliceDao.get(alice).getFriends().contains(bob));
    assertFalse(bobDao.get(bob).getFriends().contains(alice));
  }
}
