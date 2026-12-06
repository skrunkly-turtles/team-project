package use_case.create_pin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.InMemoryCurrentUserSession;
import data_access.InMemoryUserDataAccessObject;
import entity.CommonUserFactory;
import entity.Pin;
import entity.User;
import interface_adapter.create_pin.CreatePinController;
import interface_adapter.create_pin.CreatePinPresenter;
import interface_adapter.create_pin.CreatePinViewModel;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import use_case.pin_details.PinCreationDraft;
import use_case.pin_details.PinCreationDraft.Visibility;
import use_case.pin_details.SelectedPassage;
import use_case.pin_image.PinImageStorage;
import use_case.select_location.SelectedLocation;

/** Checks validation, trusted ownership, audience mapping and failed-save cleanup. */
class CreatePinInteractorTest {
  /** In-memory photo substitute records newly managed copies and cleanup. */
  private static final class Images implements PinImageStorage {
    private boolean fail;
    private int stored;
    private final ArrayList<String> discarded = new ArrayList<>();

    /** Stores a fake managed reference without filesystem access. */
    public String store(String source) {
      if (fail) {
        throw new IllegalStateException("Photo failed");
      }
      stored++;
      return "managed-photo";
    }

    /** Records only explicitly discarded copies. */
    public void discard(String reference) {
      discarded.add(reference);
    }
  }

  /** Creates the real controller, interactor and presenter pipeline. */
  private static final class Fixture {
    private final InMemoryUserDataAccessObject accounts = new InMemoryUserDataAccessObject();
    private final InMemoryCurrentUserSession session = new InMemoryCurrentUserSession();
    private final Images images = new Images();
    private final CreatePinViewModel model = new CreatePinViewModel();
    private CreatePinController controller;

    /** Starts with an authenticated account. */
    Fixture() {
      accounts.save(new CommonUserFactory().create("alice", "stored-hash"));
      session.signIn("alice");
      connect(accounts);
    }

    /** Replaces storage to simulate failure at the persistence boundary. */
    private void connect(CreatePinDataAccessInterface storage) {
      controller = new CreatePinController(new CreatePinInteractor(storage, images, session,
          new CreatePinPresenter(model)));
    }
  }

  /** Network failure while fetching the account is reported without uploading a photo. */
  @Test
  void accountConnectionFailurePreservesTheDraft() {
    Fixture f = new Fixture();
    f.connect(new CreatePinDataAccessInterface() {
      public User get(String username) {
        throw new IllegalStateException("Network unavailable");
      }

      public int addPin(String username, Pin pin) {
        throw new AssertionError("Must not save");
      }
    });
    f.controller.execute(draft(Visibility.PUBLIC, "original.png"));
    assertNull(f.model.getState().pinId());
    assertTrue(f.model.getState().message().contains("connect"));
    assertEquals(0, f.images.stored);
  }

  /** Online save presentation is delivered on the UI thread for both success and failure. */
  @Test
  void onlinePresenterDispatchesToSwing() throws Exception {
    CreatePinViewModel model = new CreatePinViewModel();
    model.addPropertyChangeListener(event ->
        assertTrue(javax.swing.SwingUtilities.isEventDispatchThread()));
    CreatePinPresenter presenter =
        new CreatePinPresenter(model, javax.swing.SwingUtilities::invokeLater);
    presenter.prepareSuccessView(new CreatePinOutputData("alice", 7));
    javax.swing.SwingUtilities.invokeAndWait(() -> assertEquals(7, model.getState().pinId()));
    presenter.prepareFailureView("Could not save");
    javax.swing.SwingUtilities.invokeAndWait(() -> {
      assertNull(model.getState().pinId());
      assertEquals("Could not save", model.getState().message());
    });
  }

  /** Complete drafts create separate IDs with the requested audience and current owner. */
  @Test
  void savesBothAudiencesAndKeepsExistingPins() {
    Fixture f = new Fixture();
    f.controller.execute(draft(Visibility.FRIENDS_ONLY, null));
    f.controller.execute(draft(Visibility.PUBLIC, "original.png"));
    var pins = f.accounts.get("alice").getPins();
    assertEquals(2, pins.size());
    assertEquals(1, pins.get(0).getId());
    assertEquals(2, pins.get(1).getId());
    assertEquals("alice", pins.get(0).getOwner());
    assertFalse(pins.get(0).isVisible());
    assertTrue(pins.get(1).isVisible());
    assertEquals("managed-photo", pins.get(1).getImagePath());
    assertEquals("Title", pins.get(0).getPassage().getBook().getTitle());
    assertEquals("Author", pins.get(0).getPassage().getBook().getAuthor());
    assertEquals(2, pins.get(0).getPassage().getWordCount());
    assertEquals(43, pins.get(0).getCoordinate().getLatitude());
    assertEquals(-79, pins.get(0).getCoordinate().getLongitude());
    assertEquals("Thoughts", pins.get(0).getDescription());
    assertEquals(2, f.model.getState().pinId());
    assertEquals(1, f.images.stored);
  }

  /** Invalid drafts and missing sessions never reach storage or copy a photo. */
  @Test
  void rejectsIncompleteAndInvalidDrafts() {
    Fixture f = new Fixture();
    f.controller.execute(null);
    assertTrue(f.model.getState().message().contains("location"));
    f.controller
        .execute(
            new PinCreationDraft(new SelectedLocation(Double.NaN, 0), "", null, Visibility.PUBLIC));
    assertTrue(f.model.getState().message().contains("valid"));
    f.controller
        .execute(new PinCreationDraft(new SelectedLocation(1, 2), "", null, Visibility.PUBLIC));
    assertTrue(f.model.getState().message().contains("passage"));
    f.controller.execute(draft(null, null));
    assertTrue(f.model.getState().message().contains("Public"));
    f.controller.execute(new PinCreationDraft(new SelectedLocation(1, 2),
        new SelectedPassage("Title", "", "word ".repeat(251)), "", null, Visibility.PUBLIC));
    assertTrue(f.model.getState().message().contains("250"));
    f.session.signOut();
    f.controller.execute(draft(Visibility.PUBLIC, null));
    assertTrue(f.model.getState().message().contains("sign in"));
    f.session.signIn("missing");
    f.controller.execute(draft(Visibility.PUBLIC, null));
    assertNull(f.model.getState().pinId());
    assertTrue(f.accounts.get("alice").getPins().isEmpty());
    assertEquals(0, f.images.stored);
  }

  /** Storage failure cleans the new image copy, retains the input, and allows retry. */
  @Test
  void keepsDraftAndCleansPhotoWhenStorageFails() {
    Fixture f = new Fixture();
    f.connect(new CreatePinDataAccessInterface() {
      /** Uses the account fixture for authentication. */
      public User get(String username) {
        return f.accounts.get(username);
      }

      /** Simulates an unwritable account store. */
      public int addPin(String username, Pin pin) {
        throw new IllegalStateException("Disk failed");
      }
    });
    PinCreationDraft input = draft(Visibility.FRIENDS_ONLY, "original.png");
    f.controller.execute(input);
    assertNull(f.model.getState().pinId());
    assertEquals(java.util.List.of("managed-photo"), f.images.discarded);
    assertEquals("original.png", input.imagePath());
    assertEquals("  Thoughts  ", input.thoughts());
    f.connect(f.accounts);
    f.controller.execute(input);
    assertEquals(1, f.accounts.get("alice").getPins().size());
    assertNotNull(f.model.getState().pinId());
  }

  /** Photo failure cannot create a partial pin or retain an earlier success state. */
  @Test
  void photoFailureDoesNotAppendPin() {
    Fixture f = new Fixture();
    f.controller.execute(draft(Visibility.PUBLIC, null));
    f.images.fail = true;
    f.controller.execute(draft(Visibility.PUBLIC, "missing.png"));
    assertNull(f.model.getState().pinId());
    assertEquals(1, f.accounts.get("alice").getPins().size());
  }

  /** Optional thoughts, photo and author are not required to save a valid passage. */
  @Test
  void acceptsBoundaryLengthWithoutOptionalFields() {
    Fixture f = new Fixture();
    f.controller.execute(new PinCreationDraft(new SelectedLocation(-90, 180),
        new SelectedPassage("Title", null, "word ".repeat(250)), null, null, Visibility.PUBLIC));
    Pin saved = f.accounts.get("alice").getPins().get(0);
    assertEquals(250, saved.getPassage().getWordCount());
    assertEquals("", saved.getDescription());
    assertNull(saved.getImagePath());
  }

  /** Reused IDs still emit a new success event so the next draft can close. */
  @Test
  void repeatedSavedIdStillAnnouncesEverySuccess() {
    CreatePinViewModel model = new CreatePinViewModel();
    int[] events = {0};
    model.addPropertyChangeListener(event -> events[0]++);
    CreatePinPresenter presenter = new CreatePinPresenter(model);
    presenter.prepareSuccessView(new CreatePinOutputData("alice", 1));
    presenter.prepareSuccessView(new CreatePinOutputData("alice", 1));
    assertEquals(2, events[0]);
  }

  /** Creates a complete draft with controllable optional fields. */
  private static PinCreationDraft draft(Visibility visibility, String image) {
    return new PinCreationDraft(new SelectedLocation(43, -79),
        new SelectedPassage("Title", "Author", "Selected passage"), "  Thoughts  ", image,
            visibility);
  }
}
