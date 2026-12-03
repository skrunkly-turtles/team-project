package interface_adapter.change_username;

import interface_adapter.ViewManagerModel;
import javax.swing.SwingWorker;
import use_case.change_username.UsernameChangeInputBoundary;

public final class UsernameChangeController {
  private final UsernameChangeInputBoundary interactor;
  private final ViewManagerModel navigator;

  public UsernameChangeController(UsernameChangeInputBoundary interactor,
      ViewManagerModel navigator) {
    this.interactor = interactor;
    this.navigator = navigator;
  }

  public void changeUsername(String value) {
    new SwingWorker<Void, Void>() {
      @Override protected Void doInBackground() {
        interactor.changeUsername(value);
        return null;
      }
    }.execute();
  }

  public void backToSettings() { navigator.show("account-settings"); }
  public void open() { navigator.show("change-username"); }
}
