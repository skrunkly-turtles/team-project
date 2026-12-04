package view;

import interface_adapter.change_username.UsernameChangeController;
import interface_adapter.change_username.UsernameChangeState;
import interface_adapter.change_username.UsernameChangeViewModel;
import interface_adapter.profile.ProfileController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Account-only username editor; email and login credentials remain unchanged.
 */
public final class ChangeUsernameView extends JPanel {
    private final JTextField requested = new JTextField(22);
    private final JLabel status = new JLabel(" ");
    private final JButton save = new JButton("Change username");
    private boolean pending;

    /** Creates the change username screen. */
    public ChangeUsernameView(UsernameChangeController controller, UsernameChangeViewModel model,
                              ProfileController profileController) {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));
        add(new JLabel("Change Username", JLabel.CENTER), BorderLayout.NORTH);
        final JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 8, 8, 8);
        form.add(new JLabel("New username (3–24 characters):"), c);
        c.gridy++;
        form.add(requested, c);
        add(form, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        status.setHorizontalAlignment(JLabel.CENTER);
        footer.add(status, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        save.addActionListener(e -> {
            if (pending) {
                return;
            }
            pending = true;
            save.setEnabled(false);
            status.setText("Updating username...");
            controller.changeUsername(requested.getText());
        });
        JButton cancel = new JButton("Back to Account Settings");
        cancel.addActionListener(e -> controller.backToSettings());
        buttons.add(save);
        buttons.add(cancel);
        footer.add(buttons, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        model.addPropertyChangeListener(event -> {
            pending = false;
            save.setEnabled(true);
            UsernameChangeState next = (UsernameChangeState) event.getNewValue();
            status.setText(next.message());
            if (next.success()) {
                requested.setText("");
                profileController.execute();
            }
        });
    }
}
