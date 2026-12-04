package view;

import interface_adapter.friend_profile.FriendProfileController;
import interface_adapter.friend_profile.FriendProfileViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import models.Pin;
import use_case.friend_profile.FriendProfile;

/** Read-only friend profile with avatar, bio and currently shared passages. */
public final class FriendProfileView extends JPanel {
  static { Theme.install(); }

  private final JLabel avatar = new JLabel("No photo", JLabel.CENTER);
  private final JLabel identity = new JLabel("", JLabel.LEFT);
  private final JTextArea bio = new JTextArea();
  private final DefaultListModel<String> sharedPins = new DefaultListModel<>();

  public FriendProfileView(FriendProfileController controller, FriendProfileViewModel model) {
    Theme.page(this);
    setLayout(new BorderLayout(18, 14));
    setBorder(BorderFactory.createEmptyBorder(24, 35, 24, 35));
    JPanel header = new JPanel(new BorderLayout());
    header.setOpaque(false);
    JButton back = Theme.ghost(new JButton("Back to my profile"));
    back.addActionListener(e -> controller.backToProfile());
    header.add(back, BorderLayout.WEST);
    header.add(Theme.asTitle(new JLabel("Friend Profile", JLabel.RIGHT)), BorderLayout.EAST);
    add(header, BorderLayout.NORTH);

    JPanel central = new JPanel(new BorderLayout(15, 12));
    central.setOpaque(false);
    JPanel information = new Theme.Card(new BorderLayout(16, 8), 16);
    avatar.setPreferredSize(new Dimension(90, 90));
    avatar.setOpaque(true);
    avatar.setBackground(Theme.PRIMARY_SOFT);
    avatar.setForeground(Theme.MUTED);
    avatar.setFont(Theme.SMALL);
    avatar.setBorder(new Theme.RoundedBorder(Theme.BORDER, 16));
    information.add(avatar, BorderLayout.WEST);
    identity.setFont(Theme.SUBHEADING.deriveFont(Font.BOLD, 20f));
    identity.setForeground(Theme.TEXT);
    information.add(identity, BorderLayout.CENTER);
    central.add(information, BorderLayout.NORTH);
    JPanel middle = new JPanel(new BorderLayout(8, 8));
    middle.setOpaque(false);
    bio.setEditable(false);
    bio.setOpaque(false);
    bio.setBackground(new java.awt.Color(0, 0, 0, 0));   // Nimbus still paints a white box otherwise
    bio.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
    bio.setLineWrap(true);
    bio.setWrapStyleWord(true);
    bio.setRows(3);
    bio.setFont(Theme.BODY);
    bio.setForeground(Theme.MUTED);
    middle.add(bio, BorderLayout.NORTH);
    JPanel pins = new JPanel(new BorderLayout(6, 6));
    pins.setOpaque(false);
    pins.setBorder(Theme.titled("Shared pins"));
    JList<String> list = Theme.list(new JList<>(sharedPins));
    pins.add(Theme.scroll(new JScrollPane(list)), BorderLayout.CENTER);
    middle.add(pins, BorderLayout.CENTER);
    central.add(middle, BorderLayout.CENTER);
    add(central, BorderLayout.CENTER);
    model.addPropertyChangeListener(event -> render((FriendProfile) event.getNewValue()));
  }

  private void render(FriendProfile friend) {
    if (friend == null) {
      identity.setText(""); bio.setText(""); sharedPins.clear();
      avatar.setText("No photo"); avatar.setIcon(null); return;
    }
    String name = friend.displayName().isBlank() ? friend.username() : friend.displayName();
    identity.setText("<html>" + html(name) + "<br><font size='3'>@"
        + html(friend.username()) + " · Friends</font></html>");
    bio.setText(friend.bio().isBlank() ? "No bio yet." : friend.bio());
    AvatarRenderer.display(avatar, friend.avatarPng(), 76);
    sharedPins.clear();
    for (Pin pin : friend.sharedPins()) {
      String book = pin.getPassage() != null && pin.getPassage().getBook() != null
          ? pin.getPassage().getBook().getTitle() : "Saved passage";
      String passage = pin.getPassage() != null ? pin.getPassage().getText() : "";
      passage = passage == null ? "" : passage.replace('\n', ' ').trim();
      if (passage.length() > 130) { passage = passage.substring(0, 127) + "..."; }
      sharedPins.addElement(book + "  —  " + passage);
    }
    if (sharedPins.isEmpty()) { sharedPins.addElement("No shared pins yet."); }
  }

  private static String html(String input) {
    return input.replace("&", "&amp;").replace("<", "&lt;")
        .replace(">", "&gt;").replace("\"", "&quot;");
  }
}
