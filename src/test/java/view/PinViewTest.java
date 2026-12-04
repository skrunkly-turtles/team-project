package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import interface_adapter.delete_pin.DeletePinController;
import interface_adapter.delete_pin.DeletePinViewModel;
import interface_adapter.edit_pin.EditPinController;
import interface_adapter.edit_pin.EditPinViewModel;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.read_pins.ReadPinsController;
import interface_adapter.read_pins.ReadPinsState;
import interface_adapter.read_pins.ReadPinsViewModel;
import java.util.List;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import models.Pin.PinData;
import org.junit.jupiter.api.Test;

/** Verifies that My Pins is owner-only without changing accessible map data. */
class PinViewTest {
  /** Other owners' pins, including duplicate IDs, never appear in the profile list. */
  @Test
  void filtersByOwnerAndClearsAcrossAccountChanges() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      ReadPinsViewModel pins = new ReadPinsViewModel();
      ProfileViewModel profile = new ProfileViewModel();
      PinData own = new PinData(1, "alice", null, null, "Mine", false);
      PinData friend = new PinData(1, "bob", null, null, "Friend", false);
      PinData stranger = new PinData(2, "carol", null, null, "Public", true);
      List<PinData> accessible = List.of(own, friend, stranger);
      ReadPinsController read = new ReadPinsController(
          () -> pins.setState(new ReadPinsState(accessible, "")));
      PinView view = new PinView(read, pins, profile, new EditPinController(input -> {}),
          new EditPinViewModel(), new DeletePinController(input -> {}), new DeletePinViewModel());
      JList<?> list = (JList<?>) ((JScrollPane) view.getComponent(0)).getViewport().getView();
      profile.setState(new ProfileState("alice", ""));
      assertEquals(1, list.getModel().getSize());
      assertEquals(own, list.getModel().getElementAt(0));
      assertEquals(accessible, pins.getState().pins());
      pins.setState(new ReadPinsState(List.of(friend, stranger), ""));
      assertEquals(0, list.getModel().getSize());
      profile.setState(new ProfileState("bob", ""));
      assertEquals(1, list.getModel().getSize());
      assertEquals(friend, list.getModel().getElementAt(0));
      profile.setState(new ProfileState(null, ""));
      assertEquals(0, list.getModel().getSize());
      pins.setState(new ReadPinsState(accessible, ""));
      assertEquals(0, list.getModel().getSize());
    });
  }
}
