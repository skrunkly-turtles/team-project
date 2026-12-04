package view;

import interface_adapter.map.PinDetailsController;
import interface_adapter.map.PinDetailsViewModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import use_case.pin_details.PinCreationDraft;
import use_case.pin_details.PinCreationDraft.Visibility;
import use_case.pin_details.PinDetailsOutputData;

/**
 * Optional image/thoughts and audience form beside the selected map location.
 */
public class PinDetailsPanel extends JPanel {
    private final PinDetailsController controller;
    private final PinDetailsViewModel viewModel;
    private final JTextArea thoughts = new JTextArea(5, 22);
    private final JLabel location = new JLabel();
    private final JLabel source = new JLabel();
    private final JTextArea passageText = new JTextArea(5, 22);
    private final JLabel imagePreview = new JLabel("No image attached");
    private final JLabel imageStatus = new JLabel("PNG/JPEG • up to 10 MB • 20 MP");
    private final ButtonGroup audience = new ButtonGroup();
    private final JRadioButton publicChoice = new JRadioButton("Public — everyone");
    private final JRadioButton friendsChoice = new JRadioButton("Friends only — you and friends");
    private String imagePath;
    private int imageRequest;
    private boolean rendering;
    private boolean imageLoading;
    private boolean saving;
    private final java.util.Map<Component,
        Boolean> enabledBeforeSave = new java.util.IdentityHashMap<>();
    private final java.util.function.Consumer<PinCreationDraft> onCreate;
    private final JButton create = new JButton("Create Pin");
    private final JLabel saveStatus = new JLabel(" ");

    /**
     * Builds the draft form and observes presentation state.
     *
     * @param controller details request adapter
     * @param viewModel  observable draft state
     */
    public PinDetailsPanel(PinDetailsController controller, PinDetailsViewModel viewModel) {
        this(controller, viewModel, null);
    }

    /**
     * Connects the completed draft to a save action, without depending on library selection.
     *
     * @param controller details input adapter
     * @param viewModel  observable draft state
     * @param onCreate   saves a complete draft; null leaves saving unavailable
     */
    public PinDetailsPanel(PinDetailsController controller, PinDetailsViewModel viewModel,
                           java.util.function.Consumer<PinCreationDraft> onCreate) {
        super(new BorderLayout(8, 8));
        this.onCreate = onCreate;
        this.controller = controller;
        this.viewModel = viewModel;
        setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));
        setPreferredSize(new Dimension(350, 0));
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(new JLabel("Pin details"));
        form.add(location);
        form.add(source);
        passageText.setEditable(false);
        passageText.setLineWrap(true);
        passageText.setWrapStyleWord(true);
        JScrollPane passageScroll = new JScrollPane(passageText);
        passageScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        form.add(passageScroll);
        form.add(Box.createVerticalStrut(14));
        form.add(new JLabel("Your thoughts (optional)"));
        thoughts.setLineWrap(true);
        thoughts.setWrapStyleWord(true);
        JScrollPane thoughtsScroll = new JScrollPane(thoughts);
        thoughtsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        form.add(thoughtsScroll);
        form.add(Box.createVerticalStrut(14));
        form.add(new JLabel("Location photo (optional)"));
        JPanel imageActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton attach = new JButton("Attach image");
        JButton remove = new JButton("Remove image");
        attach.addActionListener(event -> chooseImage());
        remove.addActionListener(event -> {
            imageRequest++;
            imageLoading = false;
            imagePath = null;
            imagePreview.setIcon(null);
            imagePreview.setText("No image attached");
            imageStatus.setText("PNG/JPEG • up to 10 MB • 20 MP");
            flushDraft();
        });
        imageActions.add(attach);
        imageActions.add(remove);
        form.add(imageActions);
        form.add(imagePreview);
        form.add(imageStatus);
        form.add(Box.createVerticalStrut(14));
        form.add(new JLabel("Who can see this pin?"));
        for (JRadioButton choice : new JRadioButton[]{publicChoice, friendsChoice}) {
            audience.add(choice);
            form.add(choice);
            choice.addActionListener(event -> {
                if (!rendering) {
                    flushDraft();
                }
            });
        }
        form.add(Box.createVerticalGlue());
        for (Component component : form.getComponents()) {
            if (component instanceof JComponent) {
                ((JComponent) component).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }
        JScrollPane scroll = new JScrollPane(form);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
        final JPanel actions = new JPanel();
        final JButton back = new JButton("Back");
        final JButton cancel = new JButton("Cancel");
        create.setEnabled(false);
        create.setToolTipText("Choose a passage and audience before saving.");
        create.addActionListener(event -> {
            flushDraft();
            if (create.isEnabled()) {
                onCreate.accept(viewModel.getState().draft());
            }
        });
        back.addActionListener(event -> {
            flushDraft();
            controller.back();
        });
        cancel.addActionListener(event -> controller.cancel());
        actions.add(back);
        actions.add(cancel);
        actions.add(create);
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(saveStatus, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        viewModel.addPropertyChangeListener(event -> render());
        setVisible(false);
    }

    /**
     * Copies current form entries into the unsaved draft.
     */
    private void flushDraft() {
        Visibility visibility = publicChoice.isSelected() ? Visibility.PUBLIC
                : friendsChoice.isSelected() ? Visibility.FRIENDS_ONLY : null;
        controller.update(thoughts.getText(), imagePath, visibility);
    }

    /**
     * Shows the latest draft without resetting entries during ordinary edits.
     */
    private void render() {
        PinDetailsOutputData state = viewModel.getState();
        boolean editing = state.stage() == PinDetailsOutputData.Stage.EDITING;
        setVisible(editing);
        create.setEnabled(editing && !saving && !imageLoading && onCreate != null
            && state.draft() != null
                && state.draft().passage() != null && state.draft().visibility() != null);
        if (!editing) {
            imageRequest++;
            imageLoading = false;
            imageStatus.setText(imagePath == null ? "PNG/JPEG • up to 10 MB • 20 MP"
                    : new File(imagePath).getName());
        }
        PinCreationDraft draft = state.draft();
        if (draft == null) {
            thoughts.setText("");
            saveStatus.setText(" ");
            source.setText("");
            passageText.setText("");
            audience.clearSelection();
            imagePath = null;
            imagePreview.setIcon(null);
            imagePreview.setText("No image attached");
            imageStatus.setText("PNG/JPEG • up to 10 MB • 20 MP");
        } else if (editing) {
            rendering = true;
            try {
                location.setText(String.format(Locale.ROOT, "Location: %.5f, %.5f",
                        draft.location().latitude(), draft.location().longitude()));
                source.setText(draft.passage() == null ? "No passage selected"
                        : draft.passage().bookTitle()
                        + (draft.passage().author().isEmpty() ? ""
                            : " — " + draft.passage().author()));
                passageText.setText(draft.passage() == null ? "" : draft.passage().text());
                passageText.setCaretPosition(0);
                if (!thoughts.getText().equals(draft.thoughts())) {
                    thoughts.setText(draft.thoughts());
                }
                audience.clearSelection();
                if (draft.visibility() == Visibility.PUBLIC) {
                    publicChoice.setSelected(true);
                }
                if (draft.visibility() == Visibility.FRIENDS_ONLY) {
                    friendsChoice.setSelected(true);
                }
                imagePath = draft.imagePath();
            } finally {
                rendering = false;
            }
        }
        if (getParent() != null) {
            getParent().revalidate();
            getParent().repaint();
        }
    }

    /**
     * Shows validation/storage feedback without clearing any draft entries.
     *
     * @param message latest save result
     */
    public void showSaveMessage(String message) {
        saveStatus.setText(message);
    }

    /**
     * Locks form controls while an online save is in progress, preserving draft entries.
     */
    public void setSaving(boolean active) {
        if (saving == active) {
            return;
        }
        saving = active;
        if (active) {
            rememberEnabled(this);
            showSaveMessage("Saving pin…");
        } else {
            enabledBeforeSave.forEach(Component::setEnabled);
            enabledBeforeSave.clear();
            render();
        }
    }

    /**
     * Records each control's previous state before temporarily disabling it.
     */
    private void rememberEnabled(java.awt.Container container) {
        for (Component child : container.getComponents()) {
            enabledBeforeSave.put(child, child.isEnabled());
            child.setEnabled(false);
            if (child instanceof java.awt.Container nested) {
                rememberEnabled(nested);
            }
        }
    }

    /**
     * Opens the local file chooser without copying or uploading the file.
     */
    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(
            new FileNameExtensionFilter("PNG and JPEG images", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadImage(chooser.getSelectedFile().toPath());
        }
    }

    /**
     * Loads the selected image off Swing's event thread; stale results are discarded.
     *
     * @param path local image selected by the user
     */
    void loadImage(Path path) {
        final int request = ++imageRequest;
        imageLoading = true;
        create.setEnabled(false);
        imageStatus.setText("Loading image…");
        new SwingWorker<BufferedImage, Void>() {
            /** Decodes the image on a background thread. */
            @Override
            protected BufferedImage doInBackground() throws Exception {
                return LocalImagePreview.read(path);
            }

            /** Applies a successful preview only to the current, still-open form. */
            @Override
            protected void done() {
                if (request != imageRequest || !isVisible()) {
                    return;
                }
                imageLoading = false;
                try {
                    BufferedImage thumbnail = get();
                    imagePath = path.toAbsolutePath().toString();
                    imagePreview.setIcon(new ImageIcon(thumbnail));
                    imagePreview.setText("");
                    imageStatus.setText(new File(imagePath).getName());
                    flushDraft();
                } catch (Exception exception) {
                    imageStatus.setText(
                        "Cannot preview image. Choose a PNG/JPEG within the size limits.");
                    render();
                }
            }
        }.execute();
    }
}
