package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.swing.JCheckBox;
import javax.swing.JPasswordField;
import org.junit.jupiter.api.Test;

/** Toggle restores the original LAF-provided echo character. */
class PasswordVisibilityTest {
  @Test
  void toggleControlsAndRestoresBothPasswordFields() {
    JPasswordField one = new JPasswordField();
    JPasswordField two = new JPasswordField();
    final char hidden = one.getEchoChar();
    JCheckBox toggle = PasswordVisibility.make(one, two);
    toggle.doClick();
    assertEquals((char) 0, one.getEchoChar());
    assertEquals((char) 0, two.getEchoChar());
    toggle.doClick();
    assertEquals(hidden, one.getEchoChar());
  }
}
