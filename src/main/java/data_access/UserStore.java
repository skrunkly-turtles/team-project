package data_access;

import java.util.List;
import models.Pin;
import use_case.add_friend.AddFriendUserDataAccessInterface;
import use_case.change_password.ChangePasswordUserDataAccessInterface;
import use_case.delete_pin.DeletePinUserDataAccessInterface;
import use_case.edit_pin.EditPinUserDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.profile.ProfileUserDataAccessInterface;
import use_case.read_pins.ReadPinsUserDataAccessInterface;
import use_case.remove_friend.RemoveFriendDataAccessInterface;
import use_case.respond_friend.RespondFriendUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/** Common storage contract for local JSON and online Supabase compositions. */
public interface UserStore extends SignupUserDataAccessInterface,
    LoginUserDataAccessInterface, ChangePasswordUserDataAccessInterface,
    ProfileUserDataAccessInterface, AddFriendUserDataAccessInterface,
    RespondFriendUserDataAccessInterface, RemoveFriendDataAccessInterface,
    ReadPinsUserDataAccessInterface, EditPinUserDataAccessInterface,
    DeletePinUserDataAccessInterface, use_case.create_pin.CreatePinDataAccessInterface {

  /** Creates a pin when supported by the configured storage backend. */
  @Override
  default int addPin(String username, Pin pin) {
    throw new IllegalStateException("Online pin creation is not connected yet. Use JSON mode to create pins.");
  }

  /** Replaces all pins owned by the specified account. */
  void updatePins(String username, List<Pin> pins);

  /** Persists a new pin belonging to the specified account. */
  void savePin(String username, Pin pin);

  /** Updates the visibility flag of the specified account. */
  void updateVisibility(String username, boolean visible);
}
