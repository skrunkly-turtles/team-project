package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Home navigation layout with injected feature actions. */
public class HomeSidebar extends JPanel {
    static { Theme.install(); }

    private final javax.swing.JComboBox<use_case.filter_pins.PinFilter> pinFilter =
        new javax.swing.JComboBox<>(use_case.filter_pins.PinFilter.values());
    private final JButton addPin = Theme.style(new JButton("Add Pin"), Theme.ACCENT_STYLE);

    /**
     * Builds sidebar buttons; application wiring supplies their actions.
     * @param onAddPin opens the location-selection step
     * @param onFilterPins observes a change in the pin filter
     * @param onProfile opens the authenticated user's profile
     * @param onLogout requests logout through the account controller
     */
    public HomeSidebar(Runnable onAddPin, Runnable onFilterPins, Runnable onProfile, Runnable onLogout) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(true);
        setBackground(Theme.PRIMARY_DARK);
        setBorder(BorderFactory.createEmptyBorder(22, 16, 22, 16));
        // Include the dropdown arrow and sidebar padding using the current platform font.
        int sidebarWidth = Math.max(200, pinFilter.getPreferredSize().width + 40);
        setPreferredSize(new Dimension(sidebarWidth, 0));
        JLabel title = new JLabel("Passage Map");
        title.setFont(Theme.HEADING.deriveFont(21f));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(title);
        JLabel tagline = new JLabel("Pin the passages you love");
        tagline.setFont(Theme.SMALL);
        tagline.setForeground(new Color(255, 255, 255, 170));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(Box.createVerticalStrut(2));
        add(tagline);
        add(Box.createVerticalStrut(28));
        JButton profile = Theme.style(new JButton("Profile"), Theme.SIDEBAR_STYLE);
        JButton logout = Theme.style(new JButton("Log Out"), Theme.SIDEBAR_STYLE);
        addPin.addActionListener(event -> onAddPin.run());
        pinFilter.addActionListener(event -> onFilterPins.run());
        profile.addActionListener(event -> onProfile.run());
        logout.addActionListener(event -> onLogout.run());
        for (JButton button : new JButton[] {addPin}) {
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            add(button);
            add(Box.createVerticalStrut(10));
        }
        add(Box.createVerticalStrut(14));
        JLabel filterLabel = new JLabel("FILTER PINS");
        filterLabel.setFont(Theme.LABEL.deriveFont(11f));
        filterLabel.setForeground(new Color(255, 255, 255, 170));
        filterLabel.setLabelFor(pinFilter);
        filterLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(filterLabel);
        add(Box.createVerticalStrut(5));
        pinFilter.setAlignmentX(Component.LEFT_ALIGNMENT);
        pinFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        pinFilter.getAccessibleContext().setAccessibleName("Pin filter");
        add(pinFilter);
        add(Box.createVerticalGlue());
        for (JButton button : new JButton[] {profile, logout}) {
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            add(button);
            if (button == profile) {
                add(Box.createVerticalStrut(10));
            }
        }
    }

    /** Connects changes in the selected map filter. */
    public void onPinFilterChanged(java.util.function.Consumer<use_case.filter_pins.PinFilter> action) {
        pinFilter.addActionListener(event -> action.accept(
            (use_case.filter_pins.PinFilter) pinFilter.getSelectedItem()));
    }

    /** Restores the default audience when the account changes. */
    public void resetPinFilter() {
        if (pinFilter.getSelectedItem() != use_case.filter_pins.PinFilter.ALL) {
            pinFilter.setSelectedItem(use_case.filter_pins.PinFilter.ALL);
        }
    }

    /**
     * Prevents starting a second draft while pin creation is active.
     * @param active whether a creation draft is currently open
     */
    public void setCreationActive(boolean active) {
        addPin.setEnabled(!active);
    }
}
