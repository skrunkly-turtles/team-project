package view;

import interface_adapter.password_recovery.PasswordRecoveryController;
import interface_adapter.password_recovery.PasswordRecoveryState;
import interface_adapter.password_recovery.PasswordRecoveryViewModel;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/** Modal password-reset form shown only after a valid email recovery callback. */
public final class PasswordResetPopup {
  static { Theme.install(); }

  private PasswordResetPopup() { }

  /** Launches a password update without attaching recovery credentials to app login. */
  public static void show(java.awt.Component parent, String email, String accessToken,
      PasswordRecoveryController controller, PasswordRecoveryViewModel model) {
    if (!SwingUtilities.isEventDispatchThread()) {
      SwingUtilities.invokeLater(() -> show(parent, email, accessToken, controller, model));
      return;
    }
    Window owner = SwingUtilities.getWindowAncestor(parent);
    if (owner != null) {
      owner.toFront();
    }
    JDialog dialog = new JDialog(owner, "Reset Passage Map Password",
        Dialog.ModalityType.APPLICATION_MODAL);
    JPasswordField password = Theme.field(new JPasswordField(22));
    JPasswordField confirm = Theme.field(new JPasswordField(22));
    JLabel message = Theme.asStatus(new JLabel(" "));
    Theme.message(message, "Recovery link verified for " + email);
    message.setHorizontalAlignment(JLabel.LEFT);
    JButton save = Theme.primary(new JButton("Update password"));
    JButton cancel = new JButton("Cancel");
    JPanel fields = Theme.form("New password", password, "Confirm new password", confirm);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    actions.setOpaque(false);
    actions.add(cancel);
    actions.add(save);
    JPanel content = Theme.page(new JPanel(new BorderLayout(12, 14)));
    content.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
    content.add(message, BorderLayout.NORTH);
    JPanel inputArea = new JPanel(new BorderLayout(0, 8));
    inputArea.setOpaque(false);
    inputArea.add(fields, BorderLayout.CENTER);
    JPanel passwordOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    passwordOptions.setOpaque(false);
    passwordOptions.add(PasswordVisibility.make(password, confirm));
    inputArea.add(passwordOptions, BorderLayout.SOUTH);
    content.add(inputArea, BorderLayout.CENTER);
    content.add(actions, BorderLayout.SOUTH);
    dialog.setContentPane(content);
    dialog.pack();
    dialog.setMinimumSize(new java.awt.Dimension(440, 300));
    dialog.setLocationRelativeTo(owner);
    dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
    // Popups are opened once per locally validated recovery session.
    final boolean[] busy = {false};
    final boolean[] finished = {false};
    PropertyChangeListener listener = event -> {
      PasswordRecoveryState state = (PasswordRecoveryState) event.getNewValue();
      if (finished[0] || !dialog.isDisplayable()) {
        return;
      }
      Theme.message(message, state.message());
      message.setHorizontalAlignment(JLabel.LEFT);
      if (state.finished()) {
        finished[0] = true;
        controller.showLogin();
        dialog.dispose();
        JOptionPane.showMessageDialog(parent,
            "Password updated. You can now log in with your new password.",
            "Password reset", JOptionPane.INFORMATION_MESSAGE);
      }
    };
    model.addPropertyChangeListener(listener);
    save.addActionListener(event -> {
      if (busy[0]) {
        return;
      }
      char[] p = password.getPassword();
      char[] c = confirm.getPassword();
      String first = new String(p);
      String second = new String(c);
      Arrays.fill(p, '\0');
      Arrays.fill(c, '\0');
      password.setText("");
      confirm.setText("");
      busy[0] = true;
      save.setEnabled(false);
      cancel.setEnabled(false);
      message.setText("Checking your new password...");
      new SwingWorker<Void, Void>() {
        @Override
        protected Void doInBackground() {
          controller.resetFromSession(email, accessToken, first, second);
          return null;
        }
        @Override
        protected void done() {
          busy[0] = false;
          save.setEnabled(true);
          cancel.setEnabled(true);
          try {
            get();
          } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            message.setText("Password update interrupted.");
          } catch (ExecutionException exception) {
            message.setText("Password update failed. Try again or request a new link.");
          }
        }
      }.execute();
    });
    cancel.addActionListener(event -> {
      if (!busy[0]) {
        dialog.dispose();
      }
    });
    dialog.addWindowListener(new java.awt.event.WindowAdapter() {
      @Override
      public void windowClosed(java.awt.event.WindowEvent event) {
        model.removePropertyChangeListener(listener);
        if (!finished[0]) {
          new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
              controller.discardSession(accessToken);
              return null;
            }
          }.execute();
        }
      }
    });
    dialog.setVisible(true);
  }
}
