package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import entity.Book;
import entity.Coordinate;
import entity.Passage;
import entity.Pin.PinData;
import interface_adapter.delete_pin.DeletePinController;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks owner-only map actions and confirmation without displaying dialogs. */
class MapPinActionsTest {
  /** Ownership controls both offered actions and later callback execution. */
  @Test
  void offersOwnerActionsAndRechecksTheSessionBeforeUsingThem() {
    String[] user = {"alice"};
    Runnable[] callbacks = new Runnable[2];
    List<PinData> edited = new ArrayList<>();
    List<Integer> deleted = new ArrayList<>();
    MapPinActions actions = new MapPinActions(() -> user[0], (pin, edit, delete) -> {
      callbacks[0] = edit;
      callbacks[1] = delete;
    }, edited::add, pin -> true,
        new DeletePinController(input -> deleted.add(input.pinId())), message -> fail(message));
    PinData own = pin("alice");
    actions.open(own);
    assertNotNull(callbacks[0]);
    assertNotNull(callbacks[1]);
    callbacks[0].run();
    callbacks[1].run();
    assertEquals(List.of(own), edited);
    assertEquals(List.of(7), deleted);
    user[0] = "bob";
    callbacks[0].run();
    callbacks[1].run();
    assertEquals(1, edited.size());
    assertEquals(1, deleted.size());
    actions.open(own);
    assertNull(callbacks[0]);
    assertNull(callbacks[1]);
  }

  /**
   * Cancelled deletion, signed-out sessions and incomplete records cannot trigger storage actions.
   */
  @Test
  void respectsCancelAndHandlesIncompleteData() {
    String[] user = {"alice"};
    Runnable[] deletion = new Runnable[1];
    List<String> messages = new ArrayList<>();
    List<Integer> deleted = new ArrayList<>();
    int[] opened = {0};
    MapPinActions actions = new MapPinActions(() -> user[0], (pin, edit, delete) -> {
      opened[0]++;
      deletion[0] = delete;
    }, pin -> fail("Unexpected edit"), pin -> false,
        new DeletePinController(input -> deleted.add(input.pinId())), messages::add);
    actions.open(pin("alice"));
    deletion[0].run();
    assertTrue(deleted.isEmpty());
    actions.open(new PinData(8, "alice", null, null, null, false));
    assertEquals(1, messages.size());
    assertEquals(1, opened[0]);
    user[0] = null;
    actions.open(pin("alice"));
    assertEquals(1, opened[0]);
  }

  /** Provides one complete owner record. */
  private static PinData pin(String owner) {
    return new PinData(7, owner, new Coordinate(-79, 43),
        new Passage(new Book("Title", "Author", 2020), "Passage", 1), "Thoughts", true);
  }
}
