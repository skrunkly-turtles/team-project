package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.ViewManagerModel;
import interface_adapter.password_recovery.PasswordRecoveryController;
import interface_adapter.password_recovery.PasswordRecoveryPresenter;
import interface_adapter.password_recovery.PasswordRecoveryViewModel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import org.junit.jupiter.api.Test;
import use_case.password_recovery.PasswordRecoveryGateway;
import use_case.password_recovery.PasswordRecoveryInteractor;

/** Regression tests for the compact, email-only recovery screen. */
class PasswordRecoveryViewTest {
  @Test
  void showsOnlyEmailAndTwoButtons() {
    PasswordRecoveryView view = makeView();
    List<Component> children = new ArrayList<>();
    collect(view, children);
    assertEquals(1L, children.stream().filter(c -> c instanceof JTextField).count());
    assertFalse(children.stream().anyMatch(c -> c instanceof JPasswordField));
    assertFalse(children.stream().anyMatch(c -> c instanceof JScrollPane));
    assertFalse(children.stream().anyMatch(c -> c instanceof JTextArea));
    assertEquals(2L, children.stream().filter(c -> c instanceof JButton).count());
  }

  @Test
  void emailInputHasNormalHeightInsideFixedWidthForm() {
    PasswordRecoveryView view = makeView();
    List<Component> children = new ArrayList<>();
    collect(view, children);
    JTextField field = (JTextField) children.stream()
        .filter(c -> c instanceof JTextField).findFirst().orElseThrow();
    assertTrue(field.getPreferredSize().height < 50);
    assertEquals(450, view.getComponent(0).getPreferredSize().width);
  }

  private static PasswordRecoveryView makeView() {
    PasswordRecoveryViewModel model = new PasswordRecoveryViewModel();
    PasswordRecoveryGateway gateway = new PasswordRecoveryGateway() {
      @Override
      public void requestRecovery(String email, String redirect) { }

      @Override
      public void resetFromSession(String email, String token, String password) { }

      @Override
      public void discardSession(String token) { }
    };
    PasswordRecoveryController controller = new PasswordRecoveryController(
        new PasswordRecoveryInteractor(gateway, new PasswordRecoveryPresenter(model)),
        new ViewManagerModel(), email -> "http://127.0.0.1:8765/recover/test");
    return new PasswordRecoveryView(controller, model);
  }

  private static void collect(Component component, List<Component> result) {
    result.add(component);
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        collect(child, result);
      }
    }
  }
}
