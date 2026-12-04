package view;

import interface_adapter.password_recovery.PasswordRecoveryController;
import interface_adapter.password_recovery.PasswordRecoveryState;
import interface_adapter.password_recovery.PasswordRecoveryViewModel;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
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

/**
 * Compact email-only recovery form; the actual reset happens in PasswordResetPopup.
 */
public final class PasswordRecoveryView extends JPanel implements PropertyChangeListener {
    private final PasswordRecoveryController controller;
    private final JTextField emailField = new JTextField(28);
    private final JLabel status = new JLabel(" ", JLabel.CENTER);
    private final JButton sendButton = new JButton("Send reset link");
    private boolean busy;

    /** Creates the password recovery screen. */
    public PasswordRecoveryView(PasswordRecoveryController controller,
                                PasswordRecoveryViewModel model) {
        this.controller = controller;
        model.addPropertyChangeListener(this);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        // A compact panel stays centred instead of expanding into the entire window.
        JPanel form = new JPanel(new GridBagLayout());
        form.setPreferredSize(new Dimension(450, 245));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 19, 0);

        JLabel heading = new JLabel("Forgot password?", JLabel.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD,
                heading.getFont().getSize2D() + 7f));
        form.add(heading, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 7, 0);
        form.add(new JLabel("Account email"), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 12, 0);
        form.add(emailField, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 10, 0);
        form.add(status, c);

        final JPanel buttons =
            new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 0));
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

        add(form);
    }

    private void sendRecovery() {
        if (busy) {
            return;
        }
        final String email = emailField.getText().trim();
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
                    status.setText(
                        "Couldn't start recovery. Check that only one Passage Map is running.");
                }
            }
        }.execute();
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        PasswordRecoveryState next = (PasswordRecoveryState) event.getNewValue();
        status.setText(next.message());
    }
}
