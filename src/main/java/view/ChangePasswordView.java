package view;

import interface_adapter.change_password.ChangePasswordController;
import interface_adapter.change_password.ChangePasswordState;
import interface_adapter.change_password.ChangePasswordViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/** A Java Swing form to change the current authenticated account's password. */
public final class ChangePasswordView extends JPanel implements PropertyChangeListener {
  static { Theme.install(); }

  private final ChangePasswordController controller;
  private final JPasswordField currentPassword = Theme.field(new JPasswordField(20));
  private final JPasswordField newPassword = Theme.field(new JPasswordField(20));
  private final JPasswordField confirmPassword = Theme.field(new JPasswordField(20));
  private final JLabel message = Theme.asStatus(new JLabel(" "));

  /** Connects the form to its controller and observable UI state. */
  public ChangePasswordView(ChangePasswordController controller,
      ChangePasswordViewModel viewModel) {
    this.controller = controller;
    viewModel.addPropertyChangeListener(this);
    setLayout(new BorderLayout());
    Theme.Card card = new Theme.Card(new BorderLayout(0, 16), 30);
    JPanel header = new JPanel(new BorderLayout(0, 2));
    header.setOpaque(false);
    header.add(Theme.brand(), BorderLayout.NORTH);
    header.add(Theme.title("Change Password"), BorderLayout.CENTER);
    card.add(header, BorderLayout.NORTH);
    JPanel inputArea = new JPanel(new BorderLayout(0, 8));
    inputArea.setOpaque(false);
    inputArea.add(Theme.form("Current password", currentPassword,
        "New password", newPassword, "Confirm new password", confirmPassword),
        BorderLayout.CENTER);
    JPanel passwordOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    passwordOptions.setOpaque(false);
    passwordOptions.add(PasswordVisibility.make(currentPassword, newPassword, confirmPassword));
    inputArea.add(passwordOptions, BorderLayout.SOUTH);
    card.add(inputArea, BorderLayout.CENTER);
    JPanel bottom = new JPanel(new BorderLayout(0, 8));
    bottom.setOpaque(false);
    bottom.add(message, BorderLayout.NORTH);
    JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
    buttons.setOpaque(false);
    JButton save = Theme.primary(new JButton("Update Password"));
    JButton cancel = new JButton("Cancel");
    save.addActionListener(event -> submit());
    cancel.addActionListener(event -> {
      clearPasswords();
      controller.cancel();
    });
    buttons.add(save);
    buttons.add(cancel);
    bottom.add(buttons, BorderLayout.CENTER);
    card.add(bottom, BorderLayout.SOUTH);
    card.setPreferredSize(new Dimension(420, card.getPreferredSize().height));
    add(Theme.centeredPage(card), BorderLayout.CENTER);
  }

  /** Submits three credentials, then overwrites the temporary password arrays. */
  private void submit() {
    char[] oldValue = currentPassword.getPassword();
    char[] newValue = newPassword.getPassword();
    char[] repeatedValue = confirmPassword.getPassword();
    try {
      controller.execute(new String(oldValue), new String(newValue), new String(repeatedValue));
    } finally {
      Arrays.fill(oldValue, '\0');
      Arrays.fill(newValue, '\0');
      Arrays.fill(repeatedValue, '\0');
      clearPasswords();
    }
  }

  /** Clears credentials when the user submits or cancels the form. */
  private void clearPasswords() {
    currentPassword.setText("");
    newPassword.setText("");
    confirmPassword.setText("");
  }

  /** Displays the presenter's latest validation result. */
  @Override
  public void propertyChange(PropertyChangeEvent event) {
    ChangePasswordState state = (ChangePasswordState) event.getNewValue();
    Theme.message(message, state.getMessage());
  }
}
