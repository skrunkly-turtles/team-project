package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.map.PinDetailsController;
import interface_adapter.map.PinDetailsPresenter;
import interface_adapter.map.PinDetailsViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.pin_details.PinCreationDraft;
import use_case.pin_details.PinDetailsInteractor;
import use_case.pin_details.SelectedPassage;
import use_case.select_location.SelectedLocation;

/** Exercises form actions through the real controller/presenter pipeline. */
class PinDetailsPanelTest {
    @TempDir Path directory;

    /** Online saves disable repeat submissions and navigation, then restore the existing draft. */
    @Test
    void restoresControlsAfterOnlineSaving() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PinDetailsViewModel model = new PinDetailsViewModel();
            PinDetailsController controller =
                new PinDetailsController(new PinDetailsInteractor(new PinDetailsPresenter(model)));
            int[] saves = {0};
            PinDetailsPanel panel = new PinDetailsPanel(controller, model, draft -> saves[0]++);
            controller.open(new SelectedLocation(43, -79),
                new SelectedPassage("Title", "Author", "Selected passage"));
            ((AbstractButton) find(panel, JRadioButton.class, "Public — everyone")).doClick(0);
            JButton create = (JButton) find(panel, JButton.class, "Create Pin");
            assertTrue(create.isEnabled());
            panel.setSaving(true);
            assertFalse(create.isEnabled());
            assertFalse(find(panel, JButton.class, "Back").isEnabled());
            create.doClick(0);
            assertEquals(0, saves[0]);
            panel.setSaving(false);
            assertTrue(create.isEnabled());
            assertTrue(find(panel, JButton.class, "Back").isEnabled());
            assertEquals("Title", model.getState().draft().passage().bookTitle());
            create.doClick(0);
            assertEquals(1, saves[0]);
        });
    }

    /** Back retains entries; cancel clears the form and Create remains disabled in preview. */
    @Test
    void preservesAndDiscardsFormEntries() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PinDetailsViewModel model = new PinDetailsViewModel();
            PinDetailsController controller =
                new PinDetailsController(new PinDetailsInteractor(new PinDetailsPresenter(model)));
            PinDetailsPanel panel = new PinDetailsPanel(controller, model);
            assertFalse(panel.isVisible());
            controller.open(new SelectedLocation(43, -79));
            assertTrue(panel.isVisible());
            assertEquals(2, radioCount(panel));
            JTextArea thoughts = (JTextArea) find(panel, JTextArea.class, null);
            thoughts.setText("Remember this spot");
            AbstractButton friends =
                (AbstractButton) find(panel, JRadioButton.class, "Friends only — you and friends");
            friends.doClick(0);
            assertEquals(PinCreationDraft.Visibility.FRIENDS_ONLY,
                model.getState().draft().visibility());
            JButton create = (JButton) find(panel, JButton.class, "Create Pin");
            assertFalse(create.isEnabled());
            ((JButton) find(panel, JButton.class, "Back")).doClick(0);
            assertFalse(panel.isVisible());
            controller.open(new SelectedLocation(44, -80));
            assertEquals("Remember this spot", thoughts.getText());
            assertTrue(friends.isSelected());
            ((JButton) find(panel, JButton.class, "Cancel")).doClick(0);
            assertNull(model.getState().draft());
            assertEquals("", thoughts.getText());
            assertFalse(friends.isSelected());
            assertFalse(panel.isVisible());
        });
    }

    /** A selected image is previewed asynchronously, retained on Back, and removable. */
    @Test
    void imagePreviewAndRemoval() throws Exception {
        Path image = directory.resolve("image.png");
        ImageIO.write(new BufferedImage(20, 10, BufferedImage.TYPE_INT_RGB), "png", image.toFile());
        PinDetailsViewModel model = new PinDetailsViewModel();
        PinDetailsController controller =
            new PinDetailsController(new PinDetailsInteractor(new PinDetailsPresenter(model)));
        PinDetailsPanel[] panel = new PinDetailsPanel[1];
        CountDownLatch loaded = new CountDownLatch(1);
        model.addPropertyChangeListener(event -> {
            if (model.getState().draft() != null && model.getState().draft().imagePath() != null) {
                loaded.countDown();
            }
        });
        SwingUtilities.invokeAndWait(() -> {
            panel[0] = new PinDetailsPanel(controller, model);
            controller.open(new SelectedLocation(1, 2));
            panel[0].loadImage(image);
        });
        assertTrue(loaded.await(5, TimeUnit.SECONDS));
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(image.toAbsolutePath().toString(), model.getState().draft().imagePath());
            controller.back();
            controller.open(new SelectedLocation(3, 4));
            assertEquals(image.toAbsolutePath().toString(), model.getState().draft().imagePath());
            ((JButton) find(panel[0], JButton.class, "Remove image")).doClick(0);
            assertNull(model.getState().draft().imagePath());
        });
    }

    /**
     * Received source metadata is displayed as plain text without changing the selected passage.
     */
    @Test
    void showsLibrarySelectionAlongsideOptionalDetails() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PinDetailsViewModel model = new PinDetailsViewModel();
            PinDetailsController controller =
                new PinDetailsController(new PinDetailsInteractor(new PinDetailsPresenter(model)));
            PinDetailsPanel panel = new PinDetailsPanel(controller, model);
            SelectedPassage selected = new SelectedPassage("Example", "Author", "Selected text");
            controller.open(new SelectedLocation(1, 2), selected);
            JTextArea thoughts = (JTextArea) find(panel, JTextArea.class, null);
            thoughts.setText("My own thoughts");
            ((JRadioButton) find(panel, JRadioButton.class, "Friends only — you and friends"))
                .doClick(0);
            assertSame(selected, model.getState().draft().passage());
            assertEquals("My own thoughts", model.getState().draft().thoughts());
            controller.back();
            controller.open(new SelectedLocation(3, 4));
            assertSame(selected, model.getState().draft().passage());
            assertEquals("My own thoughts", thoughts.getText());
        });
    }

    /** Counts the available audience choices without depending on their order. */
    private static int radioCount(Container root) {
        int count = 0;
        for (Component child : root.getComponents()) {
            if (child instanceof JRadioButton) {
                count++;
            }
            if (child instanceof Container) {
                count += radioCount((Container) child);
            }
        }
        return count;
    }

        /**
     * Finds a control in nested form containers.
     *
     * @param root starting container
     * @param type component type
     * @param text button text, or null
     * @return matching component, or null
     */
    private static Component find(Container root, Class<?> type, String text) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)
                && (!(child instanceof JTextArea) || ((JTextArea) child).isEditable())
                    && (text == null
                    || child instanceof AbstractButton
                        && ((AbstractButton) child).getText().equals(text))) {
                        return child;
                    }
            if (child instanceof Container) {
                Component result = find((Container) child, type, text);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
