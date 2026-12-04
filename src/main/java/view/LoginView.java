package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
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

/** Login uses username locally and verified email in Supabase mode. */
public final class LoginView extends JPanel implements PropertyChangeListener {
  static { Theme.install(); }

  private final LoginController controller;
  private final JTextField usernameField = Theme.field(new JTextField(20));
  private final JPasswordField passwordField = Theme.field(new JPasswordField(20));
  private final JLabel status = Theme.asStatus(new JLabel(" "));

  public LoginView(LoginController controller, LoginViewModel viewModel) {
    this(controller, viewModel, false);
  }

  public LoginView(LoginController controller, LoginViewModel viewModel, boolean online) {
    this.controller = controller;
    viewModel.addPropertyChangeListener(this);
    setLayout(new BorderLayout());

    Theme.Card card = new Theme.Card(new BorderLayout(0, 16), 30);
    JPanel header = new JPanel(new BorderLayout(0, 2));
    header.setOpaque(false);
    header.add(Theme.brand(), BorderLayout.NORTH);
    header.add(Theme.title("Log in"), BorderLayout.CENTER);
    card.add(header, BorderLayout.NORTH);

    JPanel loginForm = new JPanel(new BorderLayout(0, 8));
    loginForm.setOpaque(false);
    loginForm.add(Theme.form(online ? "Email" : "Username", usernameField,
        "Password", passwordField), BorderLayout.CENTER);
    JPanel passwordOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    passwordOptions.setOpaque(false);
    passwordOptions.add(PasswordVisibility.make(passwordField));
    loginForm.add(passwordOptions, BorderLayout.SOUTH);
    card.add(loginForm, BorderLayout.CENTER);

    JPanel footer = new JPanel(new BorderLayout(0, 8));
    footer.setOpaque(false);
    footer.add(status, BorderLayout.NORTH);
    JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
    buttons.setOpaque(false);
    JButton loginButton = Theme.primary(new JButton("Log in"));
    JButton signupButton = new JButton("Create account");
    loginButton.addActionListener(event -> submit());
    passwordField.addActionListener(event -> submit());
    signupButton.addActionListener(event -> controller.showSignup());
    buttons.add(loginButton);
    buttons.add(signupButton);
    if (online) {
      JButton forgotButton = Theme.ghost(new JButton("Forgot password?"));
      forgotButton.addActionListener(event -> controller.showPasswordRecovery());
      buttons.add(forgotButton);
    }
    footer.add(buttons, BorderLayout.CENTER);
    card.add(footer, BorderLayout.SOUTH);
    card.setPreferredSize(new Dimension(420, card.getPreferredSize().height));
    add(Theme.centered(card), BorderLayout.CENTER);
  }

  private void submit() {
    char[] password = passwordField.getPassword();
    try {
      controller.execute(usernameField.getText(), new String(password));
    } finally {
      Arrays.fill(password, '\0');
      passwordField.setText("");
    }
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    LoginState state = (LoginState) event.getNewValue();
    Theme.message(status, state.getMessage());
  }
}
