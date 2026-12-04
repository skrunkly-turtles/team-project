package view;

import interface_adapter.account_settings.AccountSettingsController;
import interface_adapter.account_settings.AccountSettingsState;
import interface_adapter.account_settings.AccountSettingsViewModel;
import interface_adapter.change_username.UsernameChangeController;
import interface_adapter.logout.LogoutController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Dedicated, functional Account Settings page.
 */
public final class AccountSettingsView extends JPanel {
    private final AccountSettingsController controller;
    private final LogoutController logout;
    private final JCheckBox confirmLogout = new JCheckBox("Ask before logging out", true);
    private final JLabel status = new JLabel(" ");
    private boolean updating;

    /** Creates the account settings screen. */
    public AccountSettingsView(AccountSettingsController controller,
                               LogoutController logout, AccountSettingsViewModel model,
                               UsernameChangeController usernameChangeController) {
        this.controller = controller;
        this.logout = logout;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Account Settings");
        title.setFont(title.getFont().deriveFont(23f));
        header.add(title, BorderLayout.WEST);
        JButton back = new JButton("Back to profile");
        back.addActionListener(event -> controller.showProfile());
        header.add(back, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel sections = new JPanel();
        sections.setLayout(new BoxLayout(sections, BoxLayout.Y_AXIS));
        sections.add(section("Profile", "Edit display name, bio and profile picture",
                "Edit profile", controller::showEditProfile));
        sections.add(section("Username", "Choose a new, unique account username",
                "Change username", usernameChangeController::open));
        sections.add(section("Security", "Manage your account password",
                "Change password", controller::showChangePassword));
        JPanel preferences = new JPanel(new BorderLayout());
        preferences.setBorder(BorderFactory.createTitledBorder("Preferences"));
        preferences.add(confirmLogout, BorderLayout.WEST);
        confirmLogout.addActionListener(event -> {
            if (!updating) {
                controller.saveConfirmLogout(confirmLogout.isSelected());
            }
        });
        preferences.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 75));
        sections.add(preferences);
        sections.add(section("Session", "End your current session",
                "Log out", this::requestLogout));
        add(sections, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        model.addPropertyChangeListener(event -> {
            AccountSettingsState value = (AccountSettingsState) event.getNewValue();
            updating = true;
            try {
                confirmLogout.setSelected(value.details().confirmLogout());
            } finally {
                updating = false;
            }
            status.setText(value.message().isBlank() ? " " : value.message());
        });
    }

    private static JPanel section(String title, String description, String action,
        Runnable callback) {
        JPanel panel = new JPanel(new BorderLayout(12, 5));
        panel.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 110));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        JPanel words = new JPanel(new GridLayout(2, 1));
        words.add(new JLabel(title));
        words.add(new JLabel(description));
        panel.add(words, BorderLayout.CENTER);
        JButton button = new JButton(action);
        button.addActionListener(event -> callback.run());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(button);
        panel.add(right, BorderLayout.EAST);
        return panel;
    }

    private void requestLogout() {
        if (controller.shouldConfirmLogout()
                && !java.awt.GraphicsEnvironment.isHeadless()
                && JOptionPane.showConfirmDialog(this, "Log out of your account?",
                "Confirm logout", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        logout.execute();
    }
}
