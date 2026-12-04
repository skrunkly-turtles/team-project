package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Registration form; optional email input is used only in Supabase mode. */
public final class SignupView extends JPanel implements PropertyChangeListener {
  static { Theme.install(); }

  private final SignupController controller;
  private final boolean online;
  private final JTextField usernameField = Theme.field(new JTextField(20));
  private final JTextField emailField = Theme.field(new JTextField(20));
  private final JPasswordField passwordField = Theme.field(new JPasswordField(20));
  private final JPasswordField confirmField = Theme.field(new JPasswordField(20));
  private final JLabel status = Theme.asStatus(new JLabel(" "));

  public SignupView(SignupController controller, SignupViewModel viewModel) {
    this(controller, viewModel, false);
  }

  public SignupView(SignupController controller, SignupViewModel viewModel, boolean online) {
    this.controller = controller;
    this.online = online;
    viewModel.addPropertyChangeListener(this);
    setLayout(new BorderLayout());

    Theme.Card card = new Theme.Card(new BorderLayout(0, 16), 30);
    JPanel header = new JPanel(new BorderLayout(0, 2));
    header.setOpaque(false);
    header.add(Theme.brand(), BorderLayout.NORTH);
    header.add(Theme.title("Create account"), BorderLayout.CENTER);
    card.add(header, BorderLayout.NORTH);

    JPanel inputArea = new JPanel(new BorderLayout(0, 8));
    inputArea.setOpaque(false);
    JPanel fields = online
        ? Theme.form("Username", usernameField, "Email", emailField,
            "Password", passwordField, "Confirm password", confirmField)
        : Theme.form("Username", usernameField,
            "Password", passwordField, "Confirm password", confirmField);
    inputArea.add(fields, BorderLayout.CENTER);
    JPanel passwordOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    passwordOptions.setOpaque(false);
    passwordOptions.add(PasswordVisibility.make(passwordField, confirmField));
    inputArea.add(passwordOptions, BorderLayout.SOUTH);
    card.add(inputArea, BorderLayout.CENTER);

    JPanel bottom = new JPanel(new BorderLayout(0, 8));
    bottom.setOpaque(false);
    JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
    buttons.setOpaque(false);
    JButton create = Theme.primary(new JButton("Create account"));
    JButton cancel = new JButton("Back to login");
    create.addActionListener(event -> submit());
    cancel.addActionListener(event -> controller.showLogin());
    buttons.add(create);
    buttons.add(cancel);
    bottom.add(status, BorderLayout.NORTH);
    bottom.add(buttons, BorderLayout.CENTER);
    card.add(bottom, BorderLayout.SOUTH);
    card.setPreferredSize(new Dimension(420, card.getPreferredSize().height));
    add(Theme.centered(card), BorderLayout.CENTER);
  }

  private void submit() {
    char[] password = passwordField.getPassword();
    char[] confirmation = confirmField.getPassword();
    try {
      if (online) {
        controller.execute(usernameField.getText(), emailField.getText(),
            new String(password), new String(confirmation));
      } else {
        controller.execute(usernameField.getText(), new String(password),
            new String(confirmation));
      }
    } finally {
      Arrays.fill(password, '\0');
      Arrays.fill(confirmation, '\0');
      passwordField.setText("");
      confirmField.setText("");
    }
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    SignupState state = (SignupState) event.getNewValue();
    Theme.message(status, state.getMessage());
  }
}
