package view;

import javax.swing.JCheckBox;
import javax.swing.JPasswordField;

/**
 * Shared visibility control for login, signup, change and recovery password fields.
 */
public final class PasswordVisibility {
    private PasswordVisibility() {
    }

    /** Creates a check box that shows or hides the given password fields. */
    public static JCheckBox make(JPasswordField... fields) {
        JCheckBox toggle = new JCheckBox(fields.length == 1 ? "Show password" : "Show passwords");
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
