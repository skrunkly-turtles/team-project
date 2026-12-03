package interface_adapter.change_username;

import interface_adapter.ViewModel;

public final class UsernameChangeViewModel extends ViewModel<UsernameChangeState> {
  public UsernameChangeViewModel() { super(new UsernameChangeState(" ", false)); }
}
