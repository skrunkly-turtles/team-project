package view;

import javax.swing.JCheckBox;
import javax.swing.JPasswordField;

/** Shared visibility control for login, signup, change and recovery password fields. */
public final class PasswordVisibility {
  private PasswordVisibility() { }

  public static JCheckBox make(JPasswordField... fields) {
    Theme.install();
    JCheckBox toggle = new JCheckBox(fields.length == 1 ? "Show password" : "Show passwords");
    toggle.setOpaque(false);
    toggle.setFont(Theme.SMALL);
    toggle.setForeground(Theme.MUTED);
    toggle.setFocusPainted(false);
    toggle.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    char[] hidden = new char[fields.length];
    for (int index = 0; index < fields.length; index++) {
      hidden[index] = fields[index].getEchoChar();
    }
    toggle.addActionListener(event -> {
      for (int index = 0; index < fields.length; index++) {
        fields[index].setEchoChar(toggle.isSelected() ? (char) 0 : hidden[index]);
      }
    });
    return toggle;
  }
}
