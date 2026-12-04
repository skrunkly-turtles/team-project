package view;

import interface_adapter.friend_profile.FriendProfileController;
import interface_adapter.friend_profile.FriendProfileViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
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

/**
 * Read-only friend profile with avatar, bio and currently shared passages.
 */
public final class FriendProfileView extends JPanel {
    private final JLabel avatar = new JLabel("No photo", JLabel.CENTER);
    private final JLabel identity = new JLabel("", JLabel.LEFT);
    private final JTextArea bio = new JTextArea();
    private final DefaultListModel<String> sharedPins = new DefaultListModel<>();

    /** Creates the friend profile screen. */
    public FriendProfileView(FriendProfileController controller, FriendProfileViewModel model) {
        setLayout(new BorderLayout(18, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 35, 24, 35));
        JPanel header = new JPanel(new BorderLayout());
        JButton back = new JButton("Back to my profile");
        back.addActionListener(e -> controller.backToProfile());
        header.add(back, BorderLayout.WEST);
        header.add(new JLabel("Friend Profile", JLabel.RIGHT), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        final JPanel central = new JPanel(new BorderLayout(15, 12));
        JPanel information = new JPanel(new BorderLayout(16, 8));
        avatar.setPreferredSize(new Dimension(90, 90));
        information.add(avatar, BorderLayout.WEST);
        identity.setFont(identity.getFont().deriveFont(Font.BOLD, 19f));
        information.add(identity, BorderLayout.CENTER);
        central.add(information, BorderLayout.NORTH);
        final JPanel middle = new JPanel(new BorderLayout(8, 8));
        bio.setEditable(false);
        bio.setOpaque(false);
        bio.setLineWrap(true);
        bio.setWrapStyleWord(true);
        bio.setRows(3);
        middle.add(bio, BorderLayout.NORTH);
        JPanel pins = new JPanel(new BorderLayout(6, 6));
        pins.setBorder(BorderFactory.createTitledBorder("Shared pins"));
        JList<String> list = new JList<>(sharedPins);
        pins.add(new JScrollPane(list), BorderLayout.CENTER);
        middle.add(pins, BorderLayout.CENTER);
        central.add(middle, BorderLayout.CENTER);
        add(central, BorderLayout.CENTER);
        model.addPropertyChangeListener(event -> render((FriendProfile) event.getNewValue()));
    }

    private void render(FriendProfile friend) {
        if (friend == null) {
            identity.setText("");
            bio.setText("");
            sharedPins.clear();
            avatar.setText("No photo");
            avatar.setIcon(null);
            return;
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
            if (passage.length() > 130) {
                passage = passage.substring(0, 127) + "...";
            }
            sharedPins.addElement(book + "  —  " + passage);
        }
        if (sharedPins.isEmpty()) {
            sharedPins.addElement("No shared pins yet.");
        }
    }

    private static String html(String input) {
        return input.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
}
