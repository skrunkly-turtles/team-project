package view;

import interface_adapter.password_recovery.PasswordRecoveryController;
import interface_adapter.password_recovery.PasswordRecoveryState;
import interface_adapter.password_recovery.PasswordRecoveryViewModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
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

/**
 * Modal password-reset form shown only after a valid email recovery callback.
 */
public final class PasswordResetPopup {
    private PasswordResetPopup() {
    }

    /**
     * Launches a password update without attaching recovery credentials to app login.
     */
    public static void show(java.awt.Component parent, String email, String accessToken,
                            PasswordRecoveryController controller,
                                PasswordRecoveryViewModel model) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> show(parent, email, accessToken, controller, model));
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(parent);
        if (owner != null) {
            owner.toFront();
        }
        final JDialog dialog = new JDialog(owner, "Reset Passage Map Password",
                Dialog.ModalityType.APPLICATION_MODAL);
        JPasswordField password = new JPasswordField(22);
        JPasswordField confirm = new JPasswordField(22);
        final JLabel message = new JLabel("Recovery link verified for " + email);
        final JButton save = new JButton("Update password");
        final JButton cancel = new JButton("Cancel");
        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 10));
        fields.add(new JLabel("New password:"));
        fields.add(password);
        fields.add(new JLabel("Confirm new password:"));
        fields.add(confirm);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(cancel);
        actions.add(save);
        JPanel content = new JPanel(new BorderLayout(12, 14));
        content.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        content.add(message, BorderLayout.NORTH);
        JPanel inputArea = new JPanel(new BorderLayout(0, 4));
        inputArea.add(fields, BorderLayout.CENTER);
        JPanel passwordOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        passwordOptions.add(PasswordVisibility.make(password, confirm));
        inputArea.add(passwordOptions, BorderLayout.SOUTH);
        content.add(inputArea, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setMinimumSize(new java.awt.Dimension(420, 205));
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
            message.setText(state.message());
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
            final String first = new String(p);
            final String second = new String(c);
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
