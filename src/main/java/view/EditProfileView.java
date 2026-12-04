package view;

import interface_adapter.account_settings.AccountSettingsController;
import interface_adapter.account_settings.AccountSettingsState;
import interface_adapter.account_settings.AccountSettingsViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Edit the current account's optional display name, bio and profile photo. */
public final class EditProfileView extends JPanel {
  static { Theme.install(); }

  private final AccountSettingsController controller;
  private final JTextField displayName = Theme.field(new JTextField(28));
  private final JTextArea bio = new JTextArea(4, 28);
  private final JLabel photo = new JLabel("No photo", JLabel.CENTER);
  private final JLabel status = Theme.asStatus(new JLabel(" ", JLabel.CENTER));
  private boolean dirty;
  private boolean syncing;

  public EditProfileView(AccountSettingsController controller, AccountSettingsViewModel model) {
    this.controller = controller;
    setLayout(new BorderLayout());
    Theme.Card card = new Theme.Card(new BorderLayout(0, 14), 28);
    JPanel header = new JPanel(new BorderLayout(0, 2));
    header.setOpaque(false);
    header.add(Theme.brand(), BorderLayout.NORTH);
    header.add(Theme.title("Edit Profile"), BorderLayout.CENTER);
    card.add(header, BorderLayout.NORTH);
    photo.setOpaque(true);
    photo.setBackground(Theme.PRIMARY_SOFT);
    photo.setForeground(Theme.MUTED);
    photo.setFont(Theme.SMALL);
    photo.setBorder(new Theme.RoundedBorder(Theme.BORDER, 16));
    bio.setFont(Theme.BODY);
    bio.setForeground(Theme.TEXT);
    bio.setMargin(new Insets(8, 10, 8, 10));

    JPanel fields = new JPanel(new GridBagLayout());
    fields.setOpaque(false);
    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0; c.gridy = 0; c.weightx = 1;
    c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL;
    c.insets = new Insets(4, 5, 8, 5);
    fields.add(Theme.caption("Display name (up to 60 characters)"), c);
    c.gridy++; fields.add(displayName, c);
    c.gridy++; fields.add(Theme.caption("Bio (up to 280 characters)"), c);
    bio.setLineWrap(true);
    bio.setWrapStyleWord(true);
    JScrollPane bioScroll = Theme.scroll(new JScrollPane(bio));
    bioScroll.setPreferredSize(new Dimension(300, 112));
    c.gridy++; fields.add(bioScroll, c);
    c.gridy++; fields.add(Theme.caption("Profile picture"), c);
    JPanel pictureRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
    pictureRow.setOpaque(false);
    photo.setPreferredSize(new Dimension(100, 100));
    pictureRow.add(photo);
    JButton choose = new JButton("Choose photo");
    choose.addActionListener(event -> choosePhoto());
    JButton remove = new JButton("Remove photo");
    remove.addActionListener(event -> controller.removePhoto());
    pictureRow.add(choose);
    pictureRow.add(remove);
    c.gridy++; fields.add(pictureRow, c);
    card.add(fields, BorderLayout.CENTER);

    JPanel footer = new JPanel(new BorderLayout(0, 6));
    footer.setOpaque(false);
    footer.add(status, BorderLayout.NORTH);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    actions.setOpaque(false);
    JButton cancel = new JButton("Back to profile");
    cancel.addActionListener(event -> controller.showProfile());
    JButton save = Theme.primary(new JButton("Save profile"));
    save.addActionListener(event -> {
      dirty = false;
      controller.saveProfile(displayName.getText(), bio.getText());
      status.setText("Saving...");
    });
    actions.add(cancel);
    actions.add(save);
    footer.add(actions, BorderLayout.SOUTH);
    card.add(footer, BorderLayout.SOUTH);
    add(Theme.centeredPage(card), BorderLayout.CENTER);

    javax.swing.event.DocumentListener changed = new javax.swing.event.DocumentListener() {
      @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { markDirty(); }
      @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { markDirty(); }
      @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { markDirty(); }
      private void markDirty() { if (!syncing) { dirty = true; } }
    };
    displayName.getDocument().addDocumentListener(changed);
    bio.getDocument().addDocumentListener(changed);
    addComponentListener(new java.awt.event.ComponentAdapter() {
      @Override public void componentShown(java.awt.event.ComponentEvent event) {
        dirty = false;
        showValues(model.getState());
      }
    });
    model.addPropertyChangeListener(event -> {
      AccountSettingsState next = (AccountSettingsState) event.getNewValue();
      showValues(next);
    });
  }

  private void showValues(AccountSettingsState state) {
    if (!dirty) {
      syncing = true;
      try {
        displayName.setText(state.details().displayName());
        bio.setText(state.details().bio());
      } finally {
        syncing = false;
      }
    }
    AvatarRenderer.display(photo, state.details().avatarPng(), 88);
    Theme.message(status, state.message());
  }

  private void choosePhoto() {
    JFileChooser picker = new JFileChooser();
    picker.setFileFilter(new FileNameExtensionFilter("PNG or JPEG images", "png", "jpg", "jpeg"));
    if (picker.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) { return; }
    File selected = picker.getSelectedFile();
    status.setText("Uploading photo...");
    controller.savePhoto(selected.toPath());
  }
}
