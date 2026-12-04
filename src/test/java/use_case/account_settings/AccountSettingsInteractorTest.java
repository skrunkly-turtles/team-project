package use_case.account_settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import use_case.session.CurrentUserSession;

/** Profile changes must not modify unrelated account data. */
class AccountSettingsInteractorTest {
  @Test
  void savingProfileKeepsPhotoAndPreferences() {
    Fixture f = new Fixture();
    f.gateway.value = new AccountSettings("Old", "Old bio", "PNG", false);
    f.interactor.saveProfile("  New Name  ", "  New bio  ");
    assertEquals("New Name", f.gateway.value.displayName());
    assertEquals("New bio", f.gateway.value.bio());
    assertEquals("PNG", f.gateway.value.avatarPng());
    assertEquals(false, f.gateway.value.confirmLogout());
  }

  @Test
  void rejectsTooLongProfileWithoutWriting() {
    Fixture f = new Fixture();
    f.interactor.saveProfile("x".repeat(61), "ok");
    assertEquals(0, f.gateway.writes);
    assertTrue(f.presenter.message.contains("60 characters"));
  }

  @Test
  void changingLogoutPreferencePreservesProfile() {
    Fixture f = new Fixture();
    f.interactor.saveLogoutConfirmation(false);
    assertEquals(false, f.gateway.value.confirmLogout());
    assertEquals("Initial", f.gateway.value.displayName());
    f.interactor.saveLogoutConfirmation(true);
    assertTrue(f.gateway.value.confirmLogout());
  }

  @Test
  void photoIsValidatedAndRemovalOnlyChangesAvatar() {
    Fixture f = new Fixture();
    f.interactor.saveAvatar(new byte[0]);
    assertEquals(0, f.gateway.writes);
    f.interactor.saveAvatar(new byte[] {1, 2, 3});
    assertEquals("normalized", f.gateway.value.avatarPng());
    f.interactor.removeAvatar();
    assertEquals("", f.gateway.value.avatarPng());
    assertEquals("Initial", f.gateway.value.displayName());
  }

  @Test
  void noAccountMeansNoReadOrWrite() {
    Fixture f = new Fixture();
    f.session.name = null;
    f.interactor.load();
    f.interactor.saveProfile("X", "Y");
    assertEquals(0, f.gateway.reads);
    assertEquals(0, f.gateway.writes);
  }

  private static final class Fixture {
    final FakeSession session = new FakeSession();
    final FakeGateway gateway = new FakeGateway();
    final SpyPresenter presenter = new SpyPresenter();
    final AccountSettingsInteractor interactor = new AccountSettingsInteractor(gateway,
        bytes -> "normalized", session, presenter);
  }

  private static final class FakeSession implements CurrentUserSession {
    String name = "accountA";

    public void signIn(String username) {
      name = username;
    }

    public void signOut() {
      name = null;
    }

    public String getCurrentUsername() {
      return name;
    }
  }

  private static final class FakeGateway implements AccountSettingsGateway {
    AccountSettings value = new AccountSettings("Initial", "Biography", "", true);
    int writes;
    int reads;

    public AccountSettings load(String username) {
      reads++;
      return value;
    }

    public void save(String username, AccountSettings settings) {
      writes++;
      value = settings;
    }
  }

  private static final class SpyPresenter implements AccountSettingsOutputBoundary {
    String message = "";

    public void present(AccountSettings settings, String status) {
      message = status;
    }

    public void error(String status) {
      message = status;
    }
  }
}
