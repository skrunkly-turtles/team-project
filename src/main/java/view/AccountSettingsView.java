package view;

import interface_adapter.account_settings.AccountSettingsController;
import interface_adapter.account_settings.AccountSettingsState;
import interface_adapter.account_settings.AccountSettingsViewModel;
import interface_adapter.change_username.UsernameChangeController;
import interface_adapter.logout.LogoutController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Dedicated, functional Account Settings page. */
public final class AccountSettingsView extends JPanel {
  static { Theme.install(); }

  private final AccountSettingsController controller;
  private final LogoutController logout;
  private final JCheckBox confirmLogout = new JCheckBox("Ask before logging out", true);
  private final JLabel status = Theme.asStatus(new JLabel(" "));
  private boolean updating;

  public AccountSettingsView(AccountSettingsController controller,
      LogoutController logout, AccountSettingsViewModel model,
      UsernameChangeController usernameChangeController) {
    this.controller = controller;
    this.logout = logout;
    Theme.page(this);
    setLayout(new BorderLayout(12, 14));
    setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
    confirmLogout.setOpaque(false);
    confirmLogout.setFont(Theme.BODY);
    JPanel header = new JPanel(new BorderLayout());
    header.setOpaque(false);
    JLabel title = Theme.asTitle(new JLabel("Account Settings"));
    header.add(title, BorderLayout.WEST);
    JButton back = new JButton("Back to profile");
    back.addActionListener(event -> controller.showProfile());
    header.add(back, BorderLayout.EAST);
    add(header, BorderLayout.NORTH);

    JPanel sections = new JPanel();
    sections.setOpaque(false);
    sections.setLayout(new BoxLayout(sections, BoxLayout.Y_AXIS));
    sections.add(section("Profile", "Edit display name, bio and profile picture",
        "Edit profile", controller::showEditProfile));
    sections.add(section("Username", "Choose a new, unique account username",
        "Change username", usernameChangeController::open));
    sections.add(section("Security", "Manage your account password",
        "Change password", controller::showChangePassword));
    JPanel preferences = new Theme.Card(new BorderLayout(12, 4), 12);
    JPanel preferenceWords = new JPanel(new java.awt.GridLayout(2, 1));
    preferenceWords.setOpaque(false);
    preferenceWords.add(Theme.asSubheading(new JLabel("Preferences")));
    preferenceWords.add(confirmLogout);
    preferences.add(preferenceWords, BorderLayout.CENTER);
    confirmLogout.addActionListener(event -> {
      if (!updating) { controller.saveConfirmLogout(confirmLogout.isSelected()); }
    });
    preferences.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 92));
    preferences.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
    sections.add(preferences);
    sections.add(javax.swing.Box.createVerticalStrut(6));
    sections.add(section("Session", "End your current session",
        "Log out", this::requestLogout));
    add(sections, BorderLayout.CENTER);
    add(status, BorderLayout.SOUTH);
    model.addPropertyChangeListener(event -> {
      AccountSettingsState value = (AccountSettingsState) event.getNewValue();
      updating = true;
      try { confirmLogout.setSelected(value.details().confirmLogout()); }
      finally { updating = false; }
      Theme.message(status, value.message());
    });
  }

  private static JPanel section(String title, String description, String action, Runnable callback) {
    JPanel panel = new Theme.Card(new BorderLayout(12, 5), 12);
    panel.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 92));
    JPanel words = new JPanel(new GridLayout(2, 1));
    words.setOpaque(false);
    words.add(Theme.asSubheading(new JLabel(title)));
    words.add(Theme.asMuted(new JLabel(description)));
    panel.add(words, BorderLayout.CENTER);
    JButton button = new JButton(action);
    if ("Log out".equals(action)) { Theme.danger(button); }
    button.addActionListener(event -> callback.run());
    JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
    right.setOpaque(false);
    right.add(button);
    panel.add(right, BorderLayout.EAST);
    panel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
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
