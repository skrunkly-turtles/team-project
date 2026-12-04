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

/** Account-only username editor; email and login credentials remain unchanged. */
public final class ChangeUsernameView extends JPanel {
  static { Theme.install(); }

  private final JTextField requested = Theme.field(new JTextField(22));
  private final JLabel status = Theme.asStatus(new JLabel(" "));
  private final JButton save = Theme.primary(new JButton("Change username"));
  private boolean pending;

  public ChangeUsernameView(UsernameChangeController controller, UsernameChangeViewModel model,
      ProfileController profileController) {
    setLayout(new BorderLayout());
    Theme.Card card = new Theme.Card(new BorderLayout(0, 16), 30);
    JPanel header = new JPanel(new BorderLayout(0, 2));
    header.setOpaque(false);
    header.add(Theme.brand(), BorderLayout.NORTH);
    header.add(Theme.title("Change Username"), BorderLayout.CENTER);
    card.add(header, BorderLayout.NORTH);
    card.add(Theme.form("New username (3–24 characters)", requested), BorderLayout.CENTER);
    JPanel footer = new JPanel(new BorderLayout(0, 8));
    footer.setOpaque(false);
    footer.add(status, BorderLayout.NORTH);
    JPanel buttons = new JPanel(new java.awt.GridLayout(0, 1, 0, 8));
    buttons.setOpaque(false);
    save.addActionListener(e -> {
      if (pending) { return; }
      pending = true;
      save.setEnabled(false);
      status.setText("Updating username...");
      controller.changeUsername(requested.getText());
    });
    JButton cancel = new JButton("Back to Account Settings");
    cancel.addActionListener(e -> controller.backToSettings());
    buttons.add(save);
    buttons.add(cancel);
    footer.add(buttons, BorderLayout.CENTER);
    card.add(footer, BorderLayout.SOUTH);
    card.setPreferredSize(new java.awt.Dimension(420, card.getPreferredSize().height));
    add(Theme.centeredPage(card), BorderLayout.CENTER);
    model.addPropertyChangeListener(event -> {
      pending = false;
      save.setEnabled(true);
      UsernameChangeState next = (UsernameChangeState) event.getNewValue();
      Theme.message(status, next.message());
      if (next.success()) {
        requested.setText("");
        profileController.execute();
      }
    });
  }
}
