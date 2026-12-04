package view;

import interface_adapter.password_recovery.PasswordRecoveryController;
import interface_adapter.password_recovery.PasswordRecoveryState;
import interface_adapter.password_recovery.PasswordRecoveryViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/** Compact email-only recovery form; the actual reset happens in PasswordResetPopup. */
public final class PasswordRecoveryView extends JPanel implements PropertyChangeListener {
  static { Theme.install(); }

  private final PasswordRecoveryController controller;
  private final JTextField emailField = Theme.field(new JTextField(28));
  private final JLabel status = Theme.asStatus(new JLabel(" ", JLabel.CENTER));
  private final JButton sendButton = Theme.primary(new JButton("Send reset link"));
  private boolean busy;

  public PasswordRecoveryView(PasswordRecoveryController controller,
      PasswordRecoveryViewModel model) {
    this.controller = controller;
    model.addPropertyChangeListener(this);
    setLayout(new BorderLayout());
    setBorder(null);

    // A compact card stays centred instead of expanding into the entire window.
    JPanel form = new Theme.Card(new GridBagLayout(), 26);
    form.setPreferredSize(new Dimension(450, 290));
    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0;
    c.gridy = 0;
    c.weightx = 1;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.insets = new Insets(0, 0, 19, 0);

    JLabel heading = Theme.asTitle(new JLabel("Forgot password?", JLabel.CENTER));
    form.add(heading, c);

    c.gridy++;
    c.insets = new Insets(0, 0, 7, 0);
    form.add(Theme.caption("Account email"), c);

    c.gridy++;
    c.insets = new Insets(0, 0, 12, 0);
    form.add(emailField, c);

    c.gridy++;
    c.insets = new Insets(0, 0, 10, 0);
    form.add(status, c);

    JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 0));
    buttons.setOpaque(false);
    JButton cancelButton = new JButton("Back to login");
    sendButton.addActionListener(event -> sendRecovery());
    emailField.addActionListener(event -> sendRecovery());
    cancelButton.addActionListener(event -> {
      status.setText(" ");
      controller.showLogin();
    });
    buttons.add(sendButton);
    buttons.add(cancelButton);
    c.gridy++;
    c.insets = new Insets(0, 0, 0, 0);
    form.add(buttons, c);

    add(Theme.centered(form), BorderLayout.CENTER);
  }

  private void sendRecovery() {
    if (busy) {
      return;
    }
    String email = emailField.getText().trim();
    busy = true;
    sendButton.setEnabled(false);
    status.setText("Sending reset link...");
    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        controller.requestRecovery(email);
        return null;
      }

      @Override
      protected void done() {
        busy = false;
        sendButton.setEnabled(true);
        try {
          get();
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
          status.setText("Request interrupted. Please try again.");
        } catch (ExecutionException exception) {
          status.setText("Couldn't start recovery. Check that only one Passage Map is running.");
        }
      }
    }.execute();
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    PasswordRecoveryState next = (PasswordRecoveryState) event.getNewValue();
    Theme.message(status, next.message());
  }
}
