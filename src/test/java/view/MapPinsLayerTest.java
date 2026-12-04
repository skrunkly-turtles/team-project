package view;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.read_pins.ReadPinsState;
import interface_adapter.read_pins.ReadPinsViewModel;
import java.awt.Color;
import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import models.Book;
import models.Coordinate;
import models.Passage;
import models.Pin.PinData;
import org.junit.jupiter.api.Test;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;

/** Verifies saved-pin drawing, clicks and state changes without HTTP or native windows. */
class MapPinsLayerTest {
  /** Coincident pins remain individually reachable; refresh and logout replace stale markers. */
  @Test
  void routesOverlappingPinsAndReplacesOldState() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JXMapViewer viewer = viewer();
      ReadPinsViewModel model = new ReadPinsViewModel();
      List<List<PinData>> opened = new ArrayList<>();
      final MapPinsLayer layer = new MapPinsLayer(viewer, model, () -> false, opened::add);
      PinData first = pin(1, 43, -79);
      PinData second = pin(2, 43, -79);
      model.setState(new ReadPinsState(List.of(first, second), ""));
      Point center = screen(viewer, 43, -79);
      click(viewer, center, center);
      assertEquals(List.of(first, second), opened.get(0));
      BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB);
      var graphics = image.createGraphics();
      layer.paint(graphics, viewer, 800, 600);
      graphics.dispose();
      assertEquals(new Color(165, 48, 42).getRGB(), image.getRGB(center.x + 6, center.y - 14));
      PinData moved = pin(1, 44, -80);
      model.setState(new ReadPinsState(List.of(moved), ""));
      click(viewer, center, center);
      assertEquals(1, opened.size());
      Point newPosition = screen(viewer, 44, -80);
      click(viewer, newPosition, newPosition);
      assertEquals(List.of(moved), opened.get(1));
      model.setState(new ReadPinsState(List.of(), "Please sign in"));
      click(viewer, newPosition, newPosition);
      assertEquals(2, opened.size());
    });
  }

  /**
   * Selecting a location, dragging, blank-map clicks and invalid coordinates do not open details.
   */
  @Test
  void ignoresCreationDragsAndInvalidLocations() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JXMapViewer viewer = viewer();
      ReadPinsViewModel model = new ReadPinsViewModel();
      boolean[] creating = {true};
      List<List<PinData>> opened = new ArrayList<>();
      final MapPinsLayer layer = new MapPinsLayer(viewer, model, () -> creating[0], opened::add);
      model.setState(new ReadPinsState(List.of(pin(1, 43, -79), pin(2, Double.NaN, -79)), ""));
      Point center = screen(viewer, 43, -79);
      click(viewer, center, center);
      assertTrue(opened.isEmpty());
      creating[0] = false;
      click(viewer, new Point(center.x - 30, center.y), center);
      click(viewer, new Point(10, 10), new Point(10, 10));
      assertTrue(opened.isEmpty());
      click(viewer, center, center);
      assertEquals(1, opened.get(0).size());
      BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB);
      var graphics = image.createGraphics();
      assertDoesNotThrow(() -> layer.paint(graphics, viewer, 800, 600));
      graphics.dispose();
    });
  }

  /** Constructs a tile-free viewport for geographic hit testing. */
  private static JXMapViewer viewer() {
    JXMapViewer viewer = new JXMapViewer();
    viewer.setTileFactory(new DefaultTileFactory(new MapboxTileFactoryInfo("pk.test")));
    viewer.setZoom(8);
    viewer.setSize(800, 600);
    viewer.setAddressLocation(new GeoPosition(43, -79));
    return viewer;
  }

  /** Provides one complete saved pin in the shared presentation format. */
  private static PinData pin(int id, double latitude, double longitude) {
    return new PinData(id, "alice", new Coordinate(longitude, latitude),
        new Passage(new Book("Title", "Author", 2020), "Selected words", 2), "Thoughts", true);
  }

  /** Rounds a projected pin position to a real pointer coordinate. */
  private static Point screen(JXMapViewer viewer, double latitude, double longitude) {
    var position = viewer.convertGeoPositionToPoint(new GeoPosition(latitude, longitude));
    return new Point((int) Math.round(position.getX()), (int) Math.round(position.getY()));
  }

  /** Sends a press/release pair; displacement distinguishes a click from a drag. */
  private static void click(JXMapViewer viewer, Point start, Point end) {
    viewer.dispatchEvent(new MouseEvent(viewer, MouseEvent.MOUSE_PRESSED, 0,
        InputEvent.BUTTON1_DOWN_MASK, start.x, start.y, 1, false, MouseEvent.BUTTON1));
    viewer.dispatchEvent(new MouseEvent(viewer, MouseEvent.MOUSE_RELEASED, 1,
        0, end.x, end.y, 1, false, MouseEvent.BUTTON1));
  }
}
