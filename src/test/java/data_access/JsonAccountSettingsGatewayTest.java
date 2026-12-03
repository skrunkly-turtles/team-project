package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import use_case.account_settings.AccountSettings;

/** New account fields persist independently from the existing JSON user store. */
class JsonAccountSettingsGatewayTest {
  @Test
  void persistsTwoIndependentProfilesWithoutTouchingUsersJson() throws Exception {
    Path folder = Files.createTempDirectory("account-settings-test-");
    Path users = folder.resolve("users.json");
    Path settings = folder.resolve("account-settings.json");
    Files.writeString(users, "protected original JSON data", StandardCharsets.UTF_8);
    JsonAccountSettingsGateway gateway = new JsonAccountSettingsGateway(settings);
    gateway.save("alice", new AccountSettings("Alice", "Reading", "avatar", false));
    gateway.save("bob", new AccountSettings("Bobby", "Books", "", true));
    JsonAccountSettingsGateway reloaded = new JsonAccountSettingsGateway(settings);
    assertEquals("Alice", reloaded.load("alice").displayName());
    assertEquals(false, reloaded.load("alice").confirmLogout());
    assertEquals("Bobby", reloaded.load("bob").displayName());
    assertEquals("protected original JSON data", Files.readString(users));
  }

  @Test
  void defaultsAreSafeForUsersWithoutSettings() throws Exception {
    Path folder = Files.createTempDirectory("account-settings-new-");
    JsonAccountSettingsGateway gateway = new JsonAccountSettingsGateway(
        folder.resolve("account-settings.json"));
    assertEquals("", gateway.load("new_user").displayName());
    assertTrue(gateway.load("new_user").confirmLogout());
  }
}
