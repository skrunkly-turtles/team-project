package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import models.Pin;
import models.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.account_settings.AccountSettings;

/** A username change must not break local friends, pending requests or existing pins. */
class JsonUsernameRenameTest {
  @TempDir Path temp;

  @Test
  void changesReferencesAndPreservesDataAfterReload() {
    Path users = temp.resolve("users.json");
    final Path preferences = temp.resolve("account-settings.json");
    JsonUserDataAccessObject store = new JsonUserDataAccessObject(users);
    ArrayList<Pin> pins = new ArrayList<>();
    pins.add(new Pin(1, "oldname", null, null, "my passage", true));
    store.save(new User("oldname", "hashedPassword", pins,
        new ArrayList<>(List.of("friend1")), new ArrayList<>(), false));
    store.save(new User("friend1", "otherPassword", new ArrayList<>(),
        new ArrayList<>(List.of("oldname")), new ArrayList<>(List.of("oldname")), false));
    JsonAccountSettingsGateway account = new JsonAccountSettingsGateway(preferences);
    account.save("oldname", new AccountSettings("Reader", "About me", "", true));
    InMemoryCurrentUserSession session = new InMemoryCurrentUserSession();
    session.signIn("oldname");
    new JsonUsernameChangeGateway(store, account, session)
        .changeUsername("oldname", "newname");

    JsonUserDataAccessObject reloaded = new JsonUserDataAccessObject(users);
    assertFalse(reloaded.existsByName("oldname"));
    assertTrue(reloaded.existsByName("newname"));
    assertEquals("newname", session.getCurrentUsername());
    assertEquals("newname", reloaded.get("newname").getPins().get(0).getOwner());
    assertTrue(reloaded.get("friend1").getFriends().contains("newname"));
    assertTrue(reloaded.get("friend1").getFriendRequests().contains("newname"));
    assertEquals("Reader", new JsonAccountSettingsGateway(preferences)
        .load("newname").displayName());
  }
}
