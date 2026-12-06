package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryCurrentUserSession;
import data_access.JsonUserDataAccessObject;
import data_access.LocalPinImageStore;
import entity.Book;
import entity.CommonUserFactory;
import entity.Coordinate;
import entity.Passage;
import entity.Pin;
import entity.User;
import interface_adapter.create_pin.CreatePinPresenter;
import interface_adapter.create_pin.CreatePinViewModel;
import interface_adapter.delete_pin.DeletePinPresenter;
import interface_adapter.delete_pin.DeletePinViewModel;
import interface_adapter.edit_pin.EditPinPresenter;
import interface_adapter.edit_pin.EditPinViewModel;
import interface_adapter.read_pins.ReadPinsPresenter;
import interface_adapter.read_pins.ReadPinsViewModel;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.create_pin.CreatePinInteractor;
import use_case.delete_pin.DeletePinInputData;
import use_case.delete_pin.DeletePinInteractor;
import use_case.edit_pin.EditPinInputData;
import use_case.edit_pin.EditPinInteractor;
import use_case.pin_details.PinCreationDraft;
import use_case.pin_details.SelectedPassage;
import use_case.read_pins.ReadPinsInteractor;
import use_case.select_location.SelectedLocation;

/**
 * Exercises creation with Katelyn's shared read/edit/delete use cases and real JSON persistence.
 */
class PinCreationLifecycleTest {
  @TempDir Path directory;

  /**
   * Created photos persist, read returns them, editing preserves them, and deletion cleans them up.
   */
  @Test
  void createdPinIsCompatibleWithReadEditAndDeleteAfterRestart() throws Exception {
    Path file = directory.resolve("users.json");
    JsonUserDataAccessObject accounts = new JsonUserDataAccessObject(file);
    accounts.save(new User("alice", "hash", new ArrayList<>(), new ArrayList<>(List.of("bob")),
        new ArrayList<>(List.of("charlie")), false));
    accounts.save(new CommonUserFactory().create("bob", "hash"));
    accounts.save(new CommonUserFactory().create("stranger", "hash"));
    InMemoryCurrentUserSession session = new InMemoryCurrentUserSession();
    session.signIn("alice");
    LocalPinImageStore images = new LocalPinImageStore(directory.resolve("photos"));
    Path original = directory.resolve("original.png");
    ImageIO.write(new BufferedImage(10, 8, BufferedImage.TYPE_INT_RGB), "png", original.toFile());
    CreatePinViewModel created = new CreatePinViewModel();
    CreatePinInteractor create =
        new CreatePinInteractor(accounts, images, session, new CreatePinPresenter(created));
    create.execute(draft(original.toString(), PinCreationDraft.Visibility.FRIENDS_ONLY));
    assertEquals(1, created.getState().pinId());
    String photo = accounts.get("alice").getPins().get(0).getImagePath();
    Files.delete(original);
    accounts = new JsonUserDataAccessObject(file);
    assertTrue(Files.exists(Path.of(photo)));
    assertEquals(List.of("bob"), accounts.get("alice").getFriends());
    assertEquals(List.of("charlie"), accounts.get("alice").getFriendRequests());
    ReadPinsViewModel read = new ReadPinsViewModel();
    ReadPinsInteractor reader =
        new ReadPinsInteractor(accounts, new ReadPinsPresenter(read), session);
    session.signIn("stranger");
    reader.execute();
    assertTrue(read.getState().pins().isEmpty());
    session.signIn("bob");
    reader.execute();
    assertEquals(photo, read.getState().pins().get(0).imagePath());
    session.signIn("alice");
    EditPinViewModel edited = new EditPinViewModel();
    new EditPinInteractor(accounts, new EditPinPresenter(edited), session, 250).execute(
        new EditPinInputData(1, "Edited thoughts", "44", "-80", "Edited passage", "Title", "Author",
            ""));
    assertTrue(edited.getState().success());
    Pin afterEdit = new JsonUserDataAccessObject(file).get("alice").getPins().get(0);
    assertEquals(photo, afterEdit.getImagePath());
    assertFalse(afterEdit.isVisible());
    assertEquals("Edited thoughts", afterEdit.getDescription());
    DeletePinViewModel deleted = new DeletePinViewModel();
    new DeletePinInteractor(accounts, new DeletePinPresenter(deleted), session, images)
        .execute(new DeletePinInputData(1));
    assertTrue(deleted.getState().success());
    assertTrue(new JsonUserDataAccessObject(file).get("alice").getPins().isEmpty());
    assertFalse(Files.exists(Path.of(photo)));
  }

  /** Concurrent appends receive different IDs and preserve account metadata. */
  @Test
  void atomicAppendsDoNotLoseExistingPins() throws Exception {
    Path file = directory.resolve("concurrent.json");
    JsonUserDataAccessObject accounts = new JsonUserDataAccessObject(file);
    accounts.save(new CommonUserFactory().create("alice", "hash"));
    Pin proposed = new Pin(999, "alice", new Coordinate(-79, 43),
        new Passage(new Book("Title", "Author", 0), "Text", 1), "", true);
    var workers = Executors.newFixedThreadPool(2);
    try {
      var first = workers.submit(() -> accounts.addPin("alice", proposed));
      var second = workers.submit(() -> accounts.addPin("alice", proposed));
      assertNotEquals(first.get(), second.get());
      assertEquals(2, new JsonUserDataAccessObject(file).get("alice").getPins().size());
    } finally {
      workers.shutdownNow();
    }
    assertThrows(IllegalStateException.class, () -> accounts.addPin("missing", proposed));
    accounts.save(new CommonUserFactory().create("bob", "hash"));
    assertThrows(IllegalStateException.class, () -> accounts.addPin("bob", proposed));
    assertTrue(accounts.get("bob").getPins().isEmpty());
  }

  /** A failed JSON write creates neither a partial pin nor a stray image copy. */
  @Test
  void failedWritePreservesStoredStateAndDiscardsNewPhoto() throws Exception {
    Path file = directory.resolve("failure.json");
    JsonUserDataAccessObject accounts = new JsonUserDataAccessObject(file);
    accounts.save(new CommonUserFactory().create("alice", "hash"));
    Files.delete(file);
    Files.createDirectory(file);
    Files.writeString(file.resolve("block"), "not replaceable");
    Path source = directory.resolve("source.png");
    ImageIO.write(new BufferedImage(5, 5, BufferedImage.TYPE_INT_RGB), "png", source.toFile());
    InMemoryCurrentUserSession session = new InMemoryCurrentUserSession();
    session.signIn("alice");
    CreatePinViewModel result = new CreatePinViewModel();
    new CreatePinInteractor(accounts, new LocalPinImageStore(directory.resolve("photos")), session,
        new CreatePinPresenter(result))
            .execute(draft(source.toString(), PinCreationDraft.Visibility.PUBLIC));
    assertNull(result.getState().pinId());
    assertTrue(accounts.get("alice").getPins().isEmpty());
    assertTrue(Files.exists(source));
    try (var files = Files.list(directory.resolve("photos"))) {
      assertEquals(0, files.count());
    }
  }

  /** Exhausted integer IDs fail without overwriting a saved pin. */
  @Test
  void exhaustedIdsNeverReplaceAnExistingPin() {
    JsonUserDataAccessObject accounts = new JsonUserDataAccessObject(directory.resolve("ids.json"));
    Pin existing = new Pin(Integer.MAX_VALUE, "alice", new Coordinate(-79, 43),
        new Passage(new Book("Title", "Author", 0), "Text", 1), "Existing", true);
    accounts.save(new User("alice", "hash", new ArrayList<>(List.of(existing)), new ArrayList<>()));
    assertThrows(IllegalStateException.class, () -> accounts.addPin("alice", existing));
    assertEquals(1, accounts.get("alice").getPins().size());
    assertEquals("Existing", accounts.get("alice").getPins().get(0).getDescription());
  }

  /** Creates a complete library-independent draft for lifecycle checks. */
  private static PinCreationDraft draft(String image, PinCreationDraft.Visibility visibility) {
    return new PinCreationDraft(new SelectedLocation(43, -79),
        new SelectedPassage("Title", "Author", "Selected passage"), "Thoughts", image, visibility);
  }
}
