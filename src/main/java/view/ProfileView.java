package view;

import interface_adapter.logout.LogoutController;
import interface_adapter.profile.ProfileController;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.account_settings.AccountSettingsController;
import interface_adapter.friend_profile.FriendProfileController;
import interface_adapter.account_settings.AccountSettingsViewModel;
import interface_adapter.account_settings.AccountSettingsState;
import interface_adapter.add_friend.AddFriendController;
import interface_adapter.remove_friend.RemoveFriendController;
import interface_adapter.respond_friend.RespondFriendController;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;

/**
 * General account profile page owned by the account developer.
 *
 * <p>Friend- and pin-management widgets are provided as Swing components by the
 * corresponding feature owners. This view does not implement their use cases.
 */
public final class ProfileView extends JPanel implements PropertyChangeListener {
  static { Theme.install(); }

  private final ProfileController controller;
  private final LogoutController logoutController;
  private final JLabel usernameLabel = Theme.asMuted(new JLabel("", SwingConstants.CENTER));
  private final JLabel statusLabel = Theme.asStatus(new JLabel(" ", SwingConstants.CENTER));
  private final JPanel friendsSlot = new JPanel(new BorderLayout());
  private final JPanel pinsSlot = new JPanel(new BorderLayout());
  private final AddFriendController addFriendController;
  private final RespondFriendController respondController;
  private final DefaultListModel<String> friendsModel = new DefaultListModel<>();
  private final JList<String> friendsList = Theme.list(new JList<>(friendsModel));
  private final DefaultListModel<String> requestsModel = new DefaultListModel<>();
  private final JList<String> requestsList = Theme.list(new JList<>(requestsModel));
  private AccountSettingsController accountSettingsController;
  private FriendProfileController friendProfileController;
  private final JLabel displayNameLabel = new JLabel("", SwingConstants.LEFT);
  private final JLabel bioLabel = new JLabel("", SwingConstants.LEFT);
  private final JLabel avatarLabel = new JLabel("No photo", SwingConstants.CENTER);
  private final RemoveFriendController removeFriendController;

  /**
   * Creates the account-owned profile shell with independently replaceable feature slots.
   *
   * @param controller controller for profile-related navigation
   * @param logoutController controller responsible for ending the active session
   * @param profileViewModel observable non-sensitive account display state
   */
  public ProfileView(ProfileController controller, LogoutController logoutController,
      ProfileViewModel profileViewModel, AddFriendController addFriendController, RemoveFriendController removeFriendController, RespondFriendController respondController) {
    this.controller = controller;
    this.logoutController = logoutController;
    this.addFriendController = addFriendController;
    this.removeFriendController = removeFriendController;
    this.respondController = respondController;
    profileViewModel.addPropertyChangeListener(this);
    friendsSlot.setOpaque(false);
    pinsSlot.setOpaque(false);
    Theme.page(this);
    setLayout(new BorderLayout(16, 16));
    setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
    add(makeHeader(), BorderLayout.NORTH);
    add(makeContent(), BorderLayout.CENTER);
    add(statusLabel, BorderLayout.SOUTH);
    setPreferredSize(new Dimension(780, 490));
  }

  /** Builds the upper row with account name and the account-actions dropdown. */
  private JPanel makeHeader() {
    JPanel header = new JPanel(new BorderLayout(12, 12));
    header.setOpaque(false);
    JLabel heading = Theme.asTitle(new JLabel("My Profile"));
    header.add(heading, BorderLayout.WEST);
    JButton back = new JButton("Back to map");
    back.addActionListener(event -> controller.showHome());
    JButton accountMenu = new JButton("Account \u25be");
    JPopupMenu menu = new JPopupMenu();
    JMenuItem settings = new JMenuItem("Account Settings");
    JMenuItem logout = new JMenuItem("Log Out");
    settings.addActionListener(event -> {
      if (accountSettingsController != null) { accountSettingsController.showSettings(); }
    });
    logout.addActionListener(event -> requestLogout());
    menu.add(settings);
    menu.addSeparator();
    menu.add(logout);
    accountMenu.addActionListener(event -> menu.show(accountMenu, 0, accountMenu.getHeight()));
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    actions.setOpaque(false);
    actions.add(back);
    actions.add(accountMenu);
    header.add(actions, BorderLayout.EAST);
    return header;
  }

  /** Builds identity display and two injection points for other members' features. */
  private JPanel makeContent() {
    JPanel content = new JPanel(new BorderLayout(14, 14));
    content.setOpaque(false);
    JPanel identity = new Theme.Card(new BorderLayout(18, 8), 14);
    JPanel names = new JPanel(new GridLayout(3, 1, 0, 4));
    names.setOpaque(false);
    displayNameLabel.setFont(Theme.SUBHEADING.deriveFont(Font.BOLD, 20f));
    displayNameLabel.setForeground(Theme.TEXT);
    bioLabel.setFont(Theme.BODY);
    bioLabel.setForeground(Theme.TEXT);
    names.add(displayNameLabel);
    usernameLabel.setHorizontalAlignment(SwingConstants.LEFT);
    names.add(usernameLabel);
    names.add(bioLabel);
    avatarLabel.setPreferredSize(new Dimension(88, 88));
    avatarLabel.setOpaque(true);
    avatarLabel.setBackground(Theme.PRIMARY_SOFT);
    avatarLabel.setForeground(Theme.MUTED);
    avatarLabel.setFont(Theme.SMALL);
    avatarLabel.setBorder(new Theme.RoundedBorder(Theme.BORDER, 16));
    identity.add(avatarLabel, BorderLayout.WEST);
    identity.add(names, BorderLayout.CENTER);
    content.add(identity, BorderLayout.NORTH);

    JPanel features = new JPanel(new GridLayout(1, 2, 16, 0));
    features.setOpaque(false);
    friendsSlot.setBorder(Theme.titled("Friends"));
    pinsSlot.setBorder(Theme.titled("My Pins"));
    setFriendsComponent(makeFriendsPanel());;
    setPinsComponent(new JLabel("Katelyn's saved-pins component goes here",
            SwingConstants.CENTER));
    features.add(friendsSlot);
    features.add(pinsSlot);
    content.add(features, BorderLayout.CENTER);
    return content;
  }

  /** Builds the friends list with an add button, and the incoming requests below it. */
  private JPanel makeFriendsPanel() {
    JPanel panel = new JPanel(new BorderLayout(8, 8));
    panel.setOpaque(false);
    JButton add = Theme.primary(new JButton("Add friend"));
    JButton remove = new JButton("Remove");
    JButton viewFriend = new JButton("View profile");
    viewFriend.addActionListener(event -> openFriendProfile());
    friendsList.addMouseListener(new java.awt.event.MouseAdapter() {
      @Override public void mouseClicked(java.awt.event.MouseEvent event) {
        if (event.getClickCount() == 2 && event.getButton() == java.awt.event.MouseEvent.BUTTON1) {
          openFriendProfile();
        }
      }
    });
    add.addActionListener(event -> openAddFriend());
    JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
    buttonRow.setOpaque(false);
    buttonRow.add(add);
    remove.addActionListener(event -> openRemoveFriend());
    buttonRow.add(remove);
    buttonRow.add(viewFriend);
    panel.add(buttonRow, BorderLayout.NORTH);

    JPanel lists = new JPanel(new GridLayout(2, 1, 0, 8));
    lists.setOpaque(false);
    lists.add(Theme.scroll(new JScrollPane(friendsList)));
    lists.add(makeRequestsPanel());
    panel.add(lists, BorderLayout.CENTER);
    return panel;
  }

  /** Opens the selected friend without changing existing remove/accept selection behavior. */
  private void openFriendProfile() {
    if (friendProfileController != null && friendsList.getSelectedValue() != null) {
      friendProfileController.viewFriend(friendsList.getSelectedValue());
    }
  }

  /** Attaches the independent, read-only friend-profile navigation feature. */
  public void attachFriendProfiles(FriendProfileController controller) {
    this.friendProfileController = controller;
  }

  /** Builds the incoming-requests list with Accept and Decline buttons. */
  private JPanel makeRequestsPanel() {
    JPanel panel = new JPanel(new BorderLayout(4, 4));
    panel.setOpaque(false);
    panel.setBorder(Theme.titled("Friend requests"));
    JButton accept = Theme.primary(new JButton("Accept"));
    JButton decline = new JButton("Decline");
    accept.addActionListener(event -> {
      String selected = requestsList.getSelectedValue();
      if (selected != null) {
        respondController.accept(selected);
      }
    });
    decline.addActionListener(event -> {
      String selected = requestsList.getSelectedValue();
      if (selected != null) {
        respondController.decline(selected);
      }
    });
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
    buttons.setOpaque(false);
    buttons.add(accept);
    buttons.add(decline);
    panel.add(Theme.scroll(new JScrollPane(requestsList)), BorderLayout.CENTER);
    panel.add(buttons, BorderLayout.SOUTH);
    return panel;
  }

  /** Asks for a username in a modal dialog and delegates to the controller. */
  private void openAddFriend() {
    String name = JOptionPane.showInputDialog(this, "Friend's username:", "Add friend",
            JOptionPane.PLAIN_MESSAGE);
    if (name != null) {
      addFriendController.execute(name.trim());
    }
  }

  /** Confirms in a modal dialog, then removes the selected friend. */
  private void openRemoveFriend() {
    String selected = friendsList.getSelectedValue();
    if (selected == null) {
      return;
    }
    int answer = JOptionPane.showConfirmDialog(this, "Remove " + selected + " from your friends?",
            "Remove friend", JOptionPane.YES_NO_OPTION);
    if (answer == JOptionPane.YES_OPTION) {
      removeFriendController.execute(selected);
    }
  }

  /**
   * Adds a real friends widget when Katelyn's implementation becomes available.
   *
   * @param component reusable friend-management Swing component
   */
  public void setFriendsComponent(JComponent component) {
    replaceSlot(friendsSlot, component);
  }

  /**
   * Adds a real pins widget when Katelyn's implementation becomes available.
   *
   * @param component reusable saved-pin Swing component
   */
  public void setPinsComponent(JComponent component) {
    replaceSlot(pinsSlot, component);
  }

  /** Replaces a placeholder with the provided feature component. */
  private void replaceSlot(JPanel slot, JComponent component) {
    slot.removeAll();
    slot.add(component, BorderLayout.CENTER);
    slot.revalidate();
    slot.repaint();
  }

  /** Connects account-only settings without changing the friends or pins components. */
  public void attachAccountSettings(AccountSettingsController accountController,
      AccountSettingsViewModel accountModel) {
    this.accountSettingsController = accountController;
    accountModel.addPropertyChangeListener(event -> {
      AccountSettingsState state = (AccountSettingsState) event.getNewValue();
      String label = state.details().displayName();
      displayNameLabel.setText(label.isBlank() ? "Your passage-map account"
          : "⁠" + label);
      String bio = state.details().bio();
      bioLabel.setText(bio.isBlank() ? "" : "⁠" + bio);
      AvatarRenderer.display(avatarLabel, state.details().avatarPng(), 72);
    });
  }

  /** Confirms if configured, then delegates the logout operation to its controller. */
  private void requestLogout() {
    if ((accountSettingsController == null || accountSettingsController.shouldConfirmLogout())
        && !java.awt.GraphicsEnvironment.isHeadless()) {
      int answer = JOptionPane.showConfirmDialog(this, "Log out of your account?",
              "Confirm logout", JOptionPane.YES_NO_OPTION);
      if (answer != JOptionPane.YES_OPTION) {
        return;
      }
    }
    logoutController.execute();
  }

  /** Applies the latest profile state without ever displaying a password hash. */
  @Override
  public void propertyChange(PropertyChangeEvent event) {
    ProfileState state = (ProfileState) event.getNewValue();
    usernameLabel.setText(state.getUsername() == null ? "" : "@" + state.getUsername());
    Theme.message(statusLabel, state.getMessage());
    friendsModel.clear();
    for (String friend : state.getFriends()) {
      friendsModel.addElement(friend);
    }
    requestsModel.clear();
    for (String request : state.getFriendRequests()) {
      requestsModel.addElement(request);
    }
  }
}
