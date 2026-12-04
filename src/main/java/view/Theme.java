package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.text.JTextComponent;

/**
 * Shared look of the whole application: palette, fonts, a flat rounded button style and a few
 * small helpers the screens use. It only relies on the Swing/AWT classes that ship with Java.
 *
 * <p>Every screen has {@code static { Theme.install(); }} so the style is set up once, before the
 * first component of that screen is created.
 */
public final class Theme {
  /** Warm "paper" background used behind every screen. */
  public static final Color BACKGROUND = new Color(0xF6F3EC);
  /** Cards, inputs and other raised surfaces. */
  public static final Color SURFACE = Color.WHITE;
  /** Main brand colour (buttons, links, selection). */
  public static final Color PRIMARY = new Color(0x1F6F78);
  /** Darker brand colour (sidebar, gradients, pressed buttons). */
  public static final Color PRIMARY_DARK = new Color(0x154E55);
  /** Very light brand tint for selections and hover states. */
  public static final Color PRIMARY_SOFT = new Color(0xDCEDEE);
  /** Warm accent used for the one most important action on a dark surface. */
  public static final Color ACCENT = new Color(0xE9A93A);
  /** Normal text. */
  public static final Color TEXT = new Color(0x23262B);
  /** Secondary text. */
  public static final Color MUTED = new Color(0x6A7078);
  /** Hairlines and input outlines. */
  public static final Color BORDER = new Color(0xDDD7CA);
  /** Errors and destructive actions. */
  public static final Color DANGER = new Color(0xB3372F);
  /** Success messages. */
  public static final Color SUCCESS = new Color(0x2E7D4F);
  /** Background of the book text in the reader. */
  public static final Color PAPER = new Color(0xFFFDF7);

  /** Normal text. */
  public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
  /** Captions and status lines. */
  public static final Font SMALL = BODY.deriveFont(12f);
  /** Buttons and field labels. */
  public static final Font LABEL = BODY.deriveFont(Font.BOLD, 13f);
  /** Section headings. */
  public static final Font SUBHEADING = BODY.deriveFont(Font.BOLD, 16f);
  /** Screen titles. */
  public static final Font HEADING = BODY.deriveFont(Font.BOLD, 24f);
  /** Book text. */
  public static final Font READER = new Font(Font.SERIF, Font.PLAIN, 18);

  /** Client property that selects a button style; see the {@code *_STYLE} constants. */
  public static final String STYLE = "theme.style";
  /** Filled brand-colour button, for the main action. */
  public static final String PRIMARY_STYLE = "primary";
  /** Outlined neutral button (the default). */
  public static final String SECONDARY_STYLE = "secondary";
  /** Filled red button, for destructive actions. */
  public static final String DANGER_STYLE = "danger";
  /** Text-only button. */
  public static final String GHOST_STYLE = "ghost";
  /** Warm filled button for dark backgrounds. */
  public static final String ACCENT_STYLE = "accent";
  /** Translucent white button for dark backgrounds. */
  public static final String SIDEBAR_STYLE = "sidebar";

  private static boolean installed;

  private Theme() { }

  /** Sets the look once for the whole application; calling it again does nothing. */
  public static synchronized void install() {
    if (installed) {
      return;
    }
    installed = true;
    UIManager.put("control", BACKGROUND);
    UIManager.put("info", SURFACE);
    UIManager.put("nimbusBase", PRIMARY);
    UIManager.put("nimbusBlueGrey", new Color(0xB9C4C4));
    UIManager.put("nimbusFocus", PRIMARY);
    UIManager.put("nimbusSelectionBackground", PRIMARY);
    UIManager.put("nimbusLightBackground", SURFACE);
    UIManager.put("text", TEXT);
    UIManager.put("defaultFont", BODY);
    try {
      for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
        if ("Nimbus".equals(info.getName())) {
          UIManager.setLookAndFeel(info.getClassName());
          break;
        }
      }
    } catch (Exception exception) {
      // Without Nimbus the screens keep the platform look, only with our colours and buttons.
    }
    UIManager.put("ButtonUI", ThemedButtonUI.class.getName());
    UIManager.put("ComboBoxUI", ThemedComboBoxUI.class.getName());
    UIManager.put("Panel.background", BACKGROUND);
    UIManager.put("OptionPane.background", BACKGROUND);
    UIManager.put("OptionPane.messageFont", BODY);
    UIManager.put("OptionPane.buttonFont", LABEL);
    UIManager.put("Label.foreground", TEXT);
    UIManager.put("CheckBox.background", BACKGROUND);
    UIManager.put("RadioButton.background", BACKGROUND);
    UIManager.put("List.selectionBackground", PRIMARY_SOFT);
    UIManager.put("List.selectionForeground", TEXT);
    UIManager.put("TextField.selectionBackground", PRIMARY_SOFT);
    UIManager.put("TextArea.selectionBackground", PRIMARY_SOFT);
    UIManager.put("TextField.selectionForeground", TEXT);
    UIManager.put("TextArea.selectionForeground", TEXT);
    UIManager.put("ToolTip.background", PRIMARY_DARK);
    UIManager.put("ToolTip.foreground", Color.WHITE);
    UIManager.put("ToolTip.border", new EmptyBorder(4, 8, 4, 8));
    UIManager.put("PopupMenu.background", SURFACE);
    UIManager.put("Menu.margin", new InsetsUIResource(4, 6, 4, 6));
    UIManager.put("MenuItem.margin", new InsetsUIResource(5, 8, 5, 8));
  }

  // ---------------------------------------------------------------- buttons

  /** Makes a button the filled brand-colour main action. */
  public static <T extends AbstractButton> T primary(T button) {
    return style(button, PRIMARY_STYLE);
  }

  /** Makes a button an outlined neutral action (what buttons are by default). */
  public static <T extends AbstractButton> T secondary(T button) {
    return style(button, SECONDARY_STYLE);
  }

  /** Makes a button a red, destructive action. */
  public static <T extends AbstractButton> T danger(T button) {
    return style(button, DANGER_STYLE);
  }

  /** Makes a button text-only. */
  public static <T extends AbstractButton> T ghost(T button) {
    return style(button, GHOST_STYLE);
  }

  /** Gives a button one of the {@code *_STYLE} looks. */
  public static <T extends AbstractButton> T style(T button, String style) {
    button.putClientProperty(STYLE, style);
    button.repaint();
    return button;
  }

  // ---------------------------------------------------------------- text

  /** A large screen title. */
  public static JLabel title(String text) {
    JLabel label = new JLabel(text);
    label.setFont(HEADING);
    label.setForeground(TEXT);
    return label;
  }

  /** The small spaced-out application name shown above a title. */
  public static JLabel brand() {
    JLabel label = new JLabel("PASSAGE MAP");
    label.setFont(LABEL.deriveFont(11f));
    label.setForeground(PRIMARY);
    return label;
  }

  /** Re-styles an existing label as a screen title. */
  public static JLabel asTitle(JLabel label) {
    label.setFont(HEADING);
    label.setForeground(TEXT);
    return label;
  }

  /** Re-styles an existing label as a section heading. */
  public static JLabel asSubheading(JLabel label) {
    label.setFont(SUBHEADING);
    label.setForeground(TEXT);
    return label;
  }

  /** Re-styles an existing label as small grey text. */
  public static JLabel asMuted(JLabel label) {
    label.setFont(SMALL);
    label.setForeground(MUTED);
    return label;
  }

  /** Re-styles an existing label as a field caption. */
  public static JLabel asCaption(JLabel label) {
    label.setFont(LABEL);
    label.setForeground(TEXT);
    return label;
  }

  /** A field caption. */
  public static JLabel caption(String text) {
    return asCaption(new JLabel(text));
  }

  /** Shows a status line: red for a problem, green for success, grey for neutral. */
  public static void showStatus(JLabel label, String message, Boolean good) {
    label.setFont(SMALL.deriveFont(Font.BOLD));
    label.setText(message == null || message.isEmpty() ? " " : message);
    label.setForeground(good == null ? MUTED : good ? SUCCESS : DANGER);
  }

  /**
   * Shows a presenter message, coloured by what it says: green for success, grey for progress
   * ("Saving..."), red for everything else.
   */
  public static void message(JLabel label, String text) {
    label.setFont(SMALL.deriveFont(Font.BOLD));
    label.setHorizontalAlignment(SwingConstants.CENTER);
    if (text == null || text.isBlank()) {
      label.setText(" ");
      return;
    }
    String lower = text.toLowerCase(java.util.Locale.ROOT);
    boolean good = false;
    for (String word : new String[] {"success", "created", "updated", "saved", "sent", "confirmed",
        "verified", "added", "removed", "accepted", "declined", "logged out"}) {
      if (lower.contains(word) && !lower.contains("not ") && !lower.contains("fail")
          && !lower.contains("couldn't") && !lower.contains("cannot")) {
        good = true;
        break;
      }
    }
    label.setText(text);
    label.setForeground(good ? SUCCESS : text.endsWith("...") ? MUTED : DANGER);
  }

  /** Prepares a label that holds status messages (centred, small). */
  public static JLabel asStatus(JLabel label) {
    label.setFont(SMALL.deriveFont(Font.BOLD));
    label.setForeground(DANGER);
    label.setHorizontalAlignment(SwingConstants.CENTER);
    return label;
  }

  // ---------------------------------------------------------------- inputs

  /** Gives a text field or text area the rounded outline that turns brand-coloured when focused. */
  public static <T extends JTextComponent> T field(T field) {
    field.setFont(BODY);
    field.setForeground(TEXT);
    field.setCaretColor(PRIMARY);
    Border normal = outline(BORDER);
    Border focused = outline(PRIMARY);
    field.setBorder(normal);
    field.addFocusListener(new FocusAdapter() {
      @Override public void focusGained(FocusEvent event) { field.setBorder(focused); }

      @Override public void focusLost(FocusEvent event) { field.setBorder(normal); }
    });
    return field;
  }

  private static Border outline(Color colour) {
    return BorderFactory.createCompoundBorder(new RoundedBorder(colour, 10),
        new EmptyBorder(7, 10, 7, 10));
  }

  /** Gives a scroll pane a thin outline and a white viewport. */
  public static JScrollPane scroll(JScrollPane pane) {
    pane.setBorder(new RoundedBorder(BORDER, 10));
    pane.getViewport().setBackground(SURFACE);
    return pane;
  }

  /** Styles a list: comfortable rows and a soft brand-coloured selection. */
  public static <T> JList<T> list(JList<T> list) {
    list.setFont(BODY);
    list.setBackground(SURFACE);
    list.setFixedCellHeight(34);
    list.setCellRenderer(new RowRenderer());
    return list;
  }

  /** Row renderer with padding, used by {@link #list(JList)} and reusable by other lists. */
  public static class RowRenderer extends DefaultListCellRenderer {
    private static final long serialVersionUID = 1L;

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
        boolean selected, boolean focused) {
      super.getListCellRendererComponent(list, value, index, selected, false);
      setBorder(new EmptyBorder(4, 12, 4, 12));
      setBackground(selected && index >= 0 ? PRIMARY_SOFT : SURFACE);
      setForeground(TEXT);
      return this;
    }
  }

  /** A titled outline for a group of controls. */
  public static Border titled(String title) {
    javax.swing.border.TitledBorder titled = BorderFactory.createTitledBorder(
        new RoundedBorder(BORDER, 12), " " + title + " ");
    titled.setTitleFont(LABEL);
    titled.setTitleColor(MUTED);
    return BorderFactory.createCompoundBorder(titled, new EmptyBorder(4, 6, 6, 6));
  }

  /**
   * Builds a form where each caption sits above its input.
   *
   * @param rows alternating caption text and component, e.g. {@code "Username", field, ...}
   */
  public static JPanel form(Object... rows) {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setOpaque(false);
    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0;
    c.weightx = 1;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.anchor = GridBagConstraints.WEST;
    int y = 0;
    for (int i = 0; i + 1 < rows.length; i += 2) {
      c.gridy = y++;
      c.insets = new Insets(i == 0 ? 0 : 12, 0, 5, 0);
      panel.add(caption((String) rows[i]), c);
      c.gridy = y++;
      c.insets = new Insets(0, 0, 0, 0);
      panel.add((Component) rows[i + 1], c);
    }
    return panel;
  }

  /** A transparent row of buttons with even spacing. */
  public static JPanel buttonRow(int alignment, Component... buttons) {
    JPanel row = new JPanel(new java.awt.FlowLayout(alignment, 10, 0));
    row.setOpaque(false);
    for (Component button : buttons) {
      row.add(button);
    }
    return row;
  }

  // ---------------------------------------------------------------- containers

  /** Paper-coloured screen background. */
  public static <T extends JComponent> T page(T panel) {
    panel.setOpaque(true);
    panel.setBackground(BACKGROUND);
    return panel;
  }

  /** Centres a card on a brand gradient: the shell of the sign-in style screens. */
  public static JPanel centered(JComponent card) {
    JPanel shell = new GradientPanel(new GridBagLayout());
    shell.add(card);
    return shell;
  }

  /** Centres a card on the plain paper background: the shell of in-app form screens. */
  public static JPanel centeredPage(JComponent card) {
    JPanel shell = page(new JPanel(new GridBagLayout()));
    shell.add(card);
    return shell;
  }

  /** A white rounded panel with a soft shadow. */
  public static final class Card extends JPanel {
    private static final long serialVersionUID = 1L;

    /** Creates an empty card with the given layout. */
    public Card(LayoutManager layout) {
      super(layout);
      setOpaque(false);
      setBorder(new EmptyBorder(14, 14, 18, 14));
    }

    /** Creates a card with padding of the given size. */
    public Card(LayoutManager layout, int padding) {
      this(layout);
      setBorder(new EmptyBorder(padding, padding, padding + 4, padding));
    }

    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w = getWidth();
      int h = getHeight();
      for (int i = 4; i >= 1; i--) {
        g2.setColor(new Color(20, 40, 45, 5));
        g2.fill(new RoundRectangle2D.Float(4 - i, 5 - i + 2, w - 8 + 2 * i, h - 8 + 2 * i,
            18 + i, 18 + i));
      }
      g2.setColor(SURFACE);
      g2.fill(new RoundRectangle2D.Float(4, 3, w - 8, h - 8, 18, 18));
      g2.setColor(BORDER);
      g2.draw(new RoundRectangle2D.Float(4.5f, 3.5f, w - 9, h - 9, 18, 18));
      g2.dispose();
      super.paintComponent(g);
    }
  }

  /** A panel filled with the brand gradient and two soft circles. */
  public static final class GradientPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    /** Creates a gradient panel with the given layout. */
    public GradientPanel(LayoutManager layout) {
      super(layout);
      setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w = getWidth();
      int h = getHeight();
      g2.setPaint(new GradientPaint(0, 0, PRIMARY_DARK, w, h, PRIMARY));
      g2.fillRect(0, 0, w, h);
      g2.setColor(new Color(255, 255, 255, 14));
      int big = Math.max(w, h) / 2;
      g2.fillOval(-big / 3, h - big * 2 / 3, big, big);
      g2.fillOval(w - big * 2 / 3, -big / 3, big, big);
      g2.dispose();
    }
  }

  /** One-pixel rounded outline. */
  public static final class RoundedBorder implements Border {
    private final Color colour;
    private final int radius;

    /** Creates an outline of the given colour and corner radius. */
    public RoundedBorder(Color colour, int radius) {
      this.colour = colour;
      this.radius = radius;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setColor(colour);
      g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, width - 1, height - 1, radius, radius));
      g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
      return new Insets(1, 1, 1, 1);
    }

    @Override
    public boolean isBorderOpaque() {
      return false;
    }
  }

  // ---------------------------------------------------------------- button look

  /** Flat, rounded button painter used for every JButton in the application. */
  public static final class ThemedButtonUI extends BasicButtonUI {
    /** Called by Swing through the {@code ButtonUI} key. */
    public static ComponentUI createUI(JComponent component) {
      return new ThemedButtonUI();
    }

    @Override
    protected void installDefaults(AbstractButton button) {
      super.installDefaults(button);
      button.setOpaque(false);
      button.setRolloverEnabled(true);
      button.setFont(LABEL);
      button.setBorder(new javax.swing.plaf.BorderUIResource.EmptyBorderUIResource(8, 16, 8, 16));
      button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize(JComponent component) {
      Dimension size = super.getPreferredSize(component);
      if (size != null) {
        size.height = Math.max(size.height, 34);
      }
      return size;
    }

    @Override
    public void paint(Graphics g, JComponent component) {
      AbstractButton button = (AbstractButton) component;
      ButtonModel model = button.getModel();
      String style = String.valueOf(button.getClientProperty(STYLE));
      boolean enabled = button.isEnabled();
      boolean hot = enabled && (model.isRollover() || model.isArmed());
      boolean pressed = enabled && model.isPressed();
      Color fill;
      Color line = null;
      switch (style) {
        case PRIMARY_STYLE:
          fill = !enabled ? new Color(0xBFD5D7) : pressed ? PRIMARY_DARK
              : hot ? new Color(0x2A8590) : PRIMARY;
          break;
        case DANGER_STYLE:
          fill = !enabled ? new Color(0xE3C4C1) : pressed ? new Color(0x8F2A24)
              : hot ? new Color(0xC9453C) : DANGER;
          break;
        case ACCENT_STYLE:
          fill = !enabled ? new Color(0xE6D9BE) : pressed ? new Color(0xC98E22)
              : hot ? new Color(0xF2B94E) : ACCENT;
          break;
        case SIDEBAR_STYLE:
          fill = new Color(255, 255, 255, !enabled ? 12 : pressed ? 60 : hot ? 46 : 26);
          break;
        case GHOST_STYLE:
          fill = hot ? PRIMARY_SOFT : new Color(0, 0, 0, 0);
          break;
        default:
          fill = pressed ? new Color(0xE9E4D8) : hot ? new Color(0xF3F0E8) : SURFACE;
          line = BORDER;
          break;
      }
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f,
          component.getWidth() - 1, component.getHeight() - 1, 12, 12);
      g2.setColor(fill);
      g2.fill(shape);
      if (line != null) {
        g2.setColor(line);
        g2.draw(shape);
      }
      if (button.hasFocus() && button.isFocusPainted()) {
        g2.setColor(new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 120));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(2, 2, component.getWidth() - 4,
            component.getHeight() - 4, 10, 10));
      }
      g2.dispose();
      super.paint(g, component);
    }

    @Override
    protected void paintText(Graphics g, JComponent component, Rectangle area, String text) {
      AbstractButton button = (AbstractButton) component;
      String style = String.valueOf(button.getClientProperty(STYLE));
      boolean enabled = button.isEnabled();
      Color colour;
      switch (style) {
        case PRIMARY_STYLE:
        case DANGER_STYLE:
          colour = enabled ? Color.WHITE : new Color(0xF4F8F8);
          break;
        case ACCENT_STYLE:
          colour = enabled ? new Color(0x3A2A05) : new Color(0x9C8F70);
          break;
        case SIDEBAR_STYLE:
          colour = enabled ? Color.WHITE : new Color(255, 255, 255, 110);
          break;
        case GHOST_STYLE:
          colour = enabled ? PRIMARY : MUTED;
          break;
        default:
          colour = enabled ? TEXT : new Color(0xA7A59D);
          break;
      }
      Graphics2D g2 = (Graphics2D) g;
      g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
          RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g2.setFont(button.getFont());
      FontMetrics metrics = g2.getFontMetrics();
      g2.setColor(colour);
      BasicGraphicsUtils.drawStringUnderlineCharAt(g2, text, button.getDisplayedMnemonicIndex(),
          area.x + getTextShiftOffset(), area.y + metrics.getAscent() + getTextShiftOffset());
    }

    @Override
    protected void paintFocus(Graphics g, AbstractButton button, Rectangle viewRect,
        Rectangle textRect, Rectangle iconRect) {
      // The focus ring is drawn in paint().
    }
  }

  // ---------------------------------------------------------------- combo box look

  /** Rounded outline drop-down with a small chevron, used for every JComboBox. */
  public static final class ThemedComboBoxUI extends BasicComboBoxUI {
    /** Called by Swing through the {@code ComboBoxUI} key. */
    public static ComponentUI createUI(JComponent component) {
      return new ThemedComboBoxUI();
    }

    @Override
    protected void installDefaults() {
      super.installDefaults();
      comboBox.setOpaque(false);
      comboBox.setBackground(SURFACE);
      comboBox.setForeground(TEXT);
      comboBox.setFont(BODY);
      comboBox.setBorder(new javax.swing.plaf.BorderUIResource(new EmptyBorder(1, 1, 1, 1)));
      comboBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected javax.swing.ListCellRenderer<Object> createRenderer() {
      return new RowRenderer();
    }

    @Override
    protected JButton createArrowButton() {
      JButton arrow = new JButton() {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
          Graphics2D g2 = (Graphics2D) g.create();
          g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
          g2.setColor(MUTED);
          g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
          int cx = getWidth() / 2;
          int cy = getHeight() / 2;
          g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
          g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
          g2.dispose();
        }
      };
      arrow.setBorder(null);
      arrow.setContentAreaFilled(false);
      arrow.setFocusable(false);
      arrow.setPreferredSize(new Dimension(28, 28));
      return arrow;
    }

    @Override
    public void paint(Graphics g, JComponent component) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f,
          component.getWidth() - 1, component.getHeight() - 1, 12, 12);
      g2.setColor(comboBox.isEnabled() ? SURFACE : BACKGROUND);
      g2.fill(shape);
      g2.setColor(comboBox.hasFocus() ? PRIMARY : BORDER);
      g2.draw(shape);
      g2.dispose();
      super.paint(g, component);
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
      // The rounded background is painted in paint().
    }

    @Override
    public Dimension getPreferredSize(JComponent component) {
      Dimension size = super.getPreferredSize(component);
      size.height = Math.max(size.height, 34);
      return size;
    }
  }
}
