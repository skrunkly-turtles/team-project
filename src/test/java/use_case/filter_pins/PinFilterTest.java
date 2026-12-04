package use_case.filter_pins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import models.Pin.PinData;
import org.junit.jupiter.api.Test;

/** Checks category overlap and ensures filtering never expands authorized input. */
class PinFilterTest {
  /** Each choice selects the correct owners or audience from authorized data. */
  @Test
  void categoriesOverlapWithoutExposingOtherPins() {
    PinData own = new PinData(1, "alice", null, null, "", true);
    PinData friend = new PinData(2, "bob", null, null, "", false);
    PinData stranger = new PinData(3, "carol", null, null, "", true);
    List<PinData> pins = List.of(own, friend, stranger);
    assertEquals(pins, PinFilter.ALL.select(pins, "alice", Set.of("bob")));
    assertEquals(List.of(own), PinFilter.OWN.select(pins, "alice", Set.of("bob")));
    assertEquals(List.of(friend), PinFilter.FRIENDS.select(pins, "alice", Set.of("bob")));
    assertEquals(List.of(own, stranger), PinFilter.PUBLIC.select(pins, "alice", Set.of("bob")));
    assertTrue(PinFilter.FRIENDS.select(pins, "alice", Set.of()).isEmpty());
    for (PinFilter filter : PinFilter.values()) {
      assertTrue(filter.select(pins, null, Set.of()).isEmpty());
      assertTrue(filter.select(List.of(), "alice", Set.of("bob")).isEmpty());
      assertFalse(filter.toString().isBlank());
    }
  }
}
