package view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.map.LocationSelectionController;
import interface_adapter.map.LocationSelectionPresenter;
import interface_adapter.map.LocationSelectionViewModel;
import interface_adapter.map.MapController;
import interface_adapter.map.MapViewModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.select_location.SelectLocationInteractor;
import use_case.select_location.SelectLocationOutputData;

/** Verifies navigation callbacks and Add Pin integration. */
class HomeSidebarTest {
    /** Filter/profile/logout delegate once; an active draft blocks duplicate creation. */
    @Test
    void routesActionsAndDisablesDuplicateDrafts() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            int[] calls = {0, 0, 0, 0};
            HomeSidebar sidebar =
                new HomeSidebar(() -> calls[0]++, () -> calls[1]++, () -> calls[2]++,
                    () -> calls[3]++);
            List<JButton> buttons = new ArrayList<>();
            for (Component component : sidebar.getComponents()) {
                if (component instanceof JButton) {
                    buttons.add((JButton) component);
                }
            }
            assertEquals(3, buttons.size());
            assertEquals("Add Pin", buttons.get(0).getText());
            assertEquals("Profile", buttons.get(1).getText());
            assertEquals("Log Out", buttons.get(2).getText());
            sidebar.setSize(180, 600);
            sidebar.doLayout();
            assertTrue(buttons.get(1).getY() > 450);
            assertTrue(buttons.get(2).getY() > buttons.get(1).getY());
            javax.swing.JComboBox<?> filter = java.util.Arrays.stream(sidebar.getComponents())
                .filter(component -> component instanceof javax.swing.JComboBox)
                .map(component -> (javax.swing.JComboBox<?>) component).findFirst().orElseThrow();
            List<use_case.filter_pins.PinFilter> selections = new ArrayList<>();
            sidebar.onPinFilterChanged(selections::add);
            filter.setSelectedItem(use_case.filter_pins.PinFilter.FRIENDS);
            assertEquals(List.of(use_case.filter_pins.PinFilter.FRIENDS), selections);
            assertTrue(filter.isVisible());
            for (JButton button : buttons) {
                button.doClick(0);
            }
            assertArrayEquals(new int[] {1, 1, 1, 1}, calls);
            sidebar.resetPinFilter();
            assertEquals(use_case.filter_pins.PinFilter.ALL, filter.getSelectedItem());
            assertTrue(filter.isVisible());
            sidebar.setCreationActive(true);
            buttons.get(0).doClick(0);
            assertEquals(1, calls[0]);
            sidebar.setCreationActive(false);
            buttons.get(0).doClick(0);
            assertEquals(2, calls[0]);
        });
    }

    /** Home mounts the sidebar and Add Pin starts the existing selection use case. */
    @Test
    void mountsSidebarAndStartsSelection() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LocationSelectionViewModel selection = new LocationSelectionViewModel();
            LocationSelectionController selectionController = new LocationSelectionController(
                    new SelectLocationInteractor(
                        new LocationSelectionPresenter(selection, location -> {})));
            HomeSidebar sidebar =
                new HomeSidebar(selectionController::start, () -> {}, () -> {}, () -> {});
            selection.addPropertyChangeListener(event -> sidebar.setCreationActive(
                    selection.getState().stage() != SelectLocationOutputData.Stage.INACTIVE));
            MapPanel map = new MapPanel(null, new MapViewModel());
            int[] initialDisplays = {0};
            HomeView home =
                new HomeView(map, new MapController(() -> initialDisplays[0]++), sidebar);
            assertSame(sidebar,
                ((BorderLayout) home.getLayout()).getLayoutComponent(BorderLayout.WEST));
            assertSame(map,
                ((BorderLayout) home.getLayout()).getLayoutComponent(BorderLayout.CENTER));
            assertEquals(1, initialDisplays[0]);
            JButton addPin = null;
            for (Component component : sidebar.getComponents()) {
                if (component instanceof JButton
                    && ((JButton) component).getText().equals("Add Pin")) {
                    addPin = (JButton) component;
                }
            }
            assertNotNull(addPin);
            addPin.doClick(0);
            assertEquals(SelectLocationOutputData.Stage.SELECTING, selection.getState().stage());
            assertFalse(addPin.isEnabled());
            selectionController.cancel();
            assertTrue(addPin.isEnabled());
        });
    }
}
