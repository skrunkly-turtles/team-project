package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import app.AppBuilder;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.WaypointPainter;
import use_case.select_location.SelectedLocation;
import view.HomeView;
import view.LoginView;
import view.MapPanel;
import view.PinDetailsPanel;
import view.ProfileView;
import view.SignupView;
import view.ViewManager;

/** Tests the assembled account UI and map without displaying a window. */
class MapAccountIntegrationTest {
  @TempDir Path directory;

  /** Signup/login reaches the map; profile returns to it; logout clears the home identity. */
  @Test
  void accountJourneyUsesTheRealMapHome() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      List<SelectedLocation> handoffs = new ArrayList<>();
      int[] filterRequests = {0};
      ViewManager screens = new AppBuilder().accountFile(directory.resolve("users.json"))
          .mapboxToken("pk.test").onLocationSelected(handoffs::add)
          .onFilterPins(() -> filterRequests[0]++).buildContent();
      assertInstanceOf(LoginView.class, visibleScreen(screens));
      click(visibleScreen(screens), "Create account");
      assertInstanceOf(SignupView.class, visibleScreen(screens));
      Container signup = visibleScreen(screens);
      fields(signup, JTextField.class).get(0).setText("maptester");
      List<JPasswordField> signupPasswords = fields(signup, JPasswordField.class);
      signupPasswords.get(0).setText("testpassword123");
      signupPasswords.get(1).setText("testpassword123");
      click(signup, "Create account");
      assertInstanceOf(LoginView.class, visibleScreen(screens));
      Container login = visibleScreen(screens);
      fields(login, JTextField.class).get(0).setText("maptester");
      fields(login, JPasswordField.class).get(0).setText("testpassword123");
      click(login, "Log in");
      Container home = visibleScreen(screens);
      assertInstanceOf(HomeView.class, home);
      assertTrue(fields(home, JLabel.class).stream()
          .anyMatch(label -> "Welcome, maptester".equals(label.getText())));
      assertEquals(1, fields(home, MapPanel.class).size());
      JXMapViewer viewer = fields(home, JXMapViewer.class).get(0);
      assertEquals(8, viewer.getZoom());
      assertEquals(43.6629, viewer.getAddressLocation().getLatitude(), 0.00001);
      fields(home, javax.swing.JComboBox.class).stream()
          .filter(box -> "Pin filter".equals(box.getAccessibleContext().getAccessibleName()))
          .findFirst().orElseThrow().setSelectedItem(use_case.filter_pins.PinFilter.OWN);
      assertEquals(1, filterRequests[0]);
      click(home, "Add Pin");
      viewer.setSize(800, 600);
      viewer.dispatchEvent(new MouseEvent(viewer, MouseEvent.MOUSE_PRESSED, 0,
          InputEvent.BUTTON1_DOWN_MASK, 400, 300, 1, false, MouseEvent.BUTTON1));
      viewer.dispatchEvent(new MouseEvent(viewer, MouseEvent.MOUSE_RELEASED, 1,
          0, 400, 300, 1, false, MouseEvent.BUTTON1));
      click(home, "Continue");
      assertEquals(1, handoffs.size());
      assertEquals(43.6629, handoffs.get(0).latitude(), 0.001);
      assertEquals(1, draftMarkerCount(viewer.getOverlayPainter()));
      click(home, "Profile");
      assertInstanceOf(ProfileView.class, visibleScreen(screens));
      click(visibleScreen(screens), "Back to map");
      assertSame(home, visibleScreen(screens));
      click(home, "Log Out");
      assertInstanceOf(LoginView.class, visibleScreen(screens));
      assertFalse(fields(home, JLabel.class).stream()
          .anyMatch(label -> "Welcome, maptester".equals(label.getText())));
      assertTrue(draftMarkerCount(viewer.getOverlayPainter()) == 0);
      assertTrue(fields(home, JButton.class).stream()
          .anyMatch(button -> "Add Pin".equals(button.getText()) && button.isEnabled()));
    });
  }

  /**
   * Missing map configuration leaves the account screens runnable and supplies setup instructions.
   */
  @Test
  void missingTokenDoesNotBreakAccountAssembly() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      ViewManager screens = new AppBuilder().accountFile(directory.resolve("empty.json"))
          .mapboxToken(null).buildContent();
      assertInstanceOf(LoginView.class, visibleScreen(screens));
      assertTrue(fields(screens, JXMapViewer.class).isEmpty());
      assertTrue(fields(screens, JLabel.class).stream()
          .anyMatch(label -> label.getText() != null
              && label.getText().contains("MAPBOX_ACCESS_TOKEN")));
    });
  }

  /** The default next step is library search; Back retains coordinates and Cancel clears them. */
  @Test
  void locationOpensLibraryAndCancelStartsFresh() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      ViewManager screens = new AppBuilder().accountFile(directory.resolve("details-users.json"))
          .mapboxToken("pk.test").buildContent();
      click(visibleScreen(screens), "Create account");
      Container signup = visibleScreen(screens);
      fields(signup, JTextField.class).get(0).setText("drafttester");
      for (JPasswordField password : fields(signup, JPasswordField.class)) {
        password.setText("testpassword123");
      }
      click(signup, "Create account");
      Container login = visibleScreen(screens);
      fields(login, JTextField.class).get(0).setText("drafttester");
      fields(login, JPasswordField.class).get(0).setText("testpassword123");
      click(login, "Log in");
      Container home = visibleScreen(screens);
      JXMapViewer viewer = fields(home, JXMapViewer.class).get(0);
      click(home, "Add Pin");
      selectMapCenter(viewer);
      click(home, "Continue");
      Container library = visibleScreen(screens);
      assertInstanceOf(view.BookSelectionPanel.class, library);
      assertEquals(1, java.util.Arrays.stream(screens.getComponents())
          .filter(Component::isVisible).count(), "Only the active card may remain visible");
      assertFalse(home.isVisible(), "The map must be hidden behind the book screen");
      assertEquals(1, fields(library, view.LookUpBookView.class).size());
      assertEquals(1, draftMarkerCount(viewer.getOverlayPainter()));
      JTextField query = fields(library, JTextField.class).get(0);
      query.setText("Keep this search");
      click(library, "Back to location");
      assertSame(home, visibleScreen(screens));
      assertTrue(fields(home, JButton.class).stream()
          .anyMatch(button -> "Continue".equals(button.getText()) && button.isEnabled()));
      click(home, "Continue");
      assertEquals("Keep this search", query.getText());
      click(library, "Cancel Add Pin");
      assertSame(home, visibleScreen(screens));
      assertTrue(draftMarkerCount(viewer.getOverlayPainter()) == 0);
      click(home, "Add Pin");
      selectMapCenter(viewer);
      click(home, "Continue");
      assertEquals("", fields(library, JTextField.class).get(0).getText());
      click(library, "Back to location");
      click(home, "Log Out");
      assertInstanceOf(LoginView.class, visibleScreen(screens));
      assertTrue(fields(library, view.LookUpBookView.class).isEmpty());
      assertTrue(draftMarkerCount(viewer.getOverlayPainter()) == 0);
    });
  }

  /** Saved markers obey shared access rules and disappear when the account signs out. */
  @Test
  void mapShowsOnlyAccessibleStoredPinsAndClearsThemOnLogout() throws Exception {
    Path file = directory.resolve("saved-pins.json");
    data_access.JsonUserDataAccessObject accounts = new data_access.JsonUserDataAccessObject(file);
    String hash = new data_access.Pbkdf2PasswordHasher().hash("testpassword123");
    entity.Passage passage =
        new entity.Passage(new entity.Book("Title", "Author", 2020), "Passage", 1);
    entity.Pin own = new entity.Pin(1, "alice", new entity.Coordinate(-79.3957, 43.6629),
        passage, "Own pin", false);
    entity.Pin publicPin = new entity.Pin(2, "bob", new entity.Coordinate(-79.3457, 43.6629),
        passage, "Public pin", true);
    entity.Pin restricted = new entity.Pin(3, "bob", new entity.Coordinate(-79.4457, 43.6629),
        passage, "Friends-only pin", false);
    accounts.save(
        new entity.User("alice", hash, new ArrayList<>(List.of(own)), new ArrayList<>(),
            new ArrayList<>(), false));
    accounts.save(new entity.User("bob", hash, new ArrayList<>(List.of(publicPin, restricted)),
        new ArrayList<>(), new ArrayList<>(), false));
    SwingUtilities.invokeAndWait(() -> {
      ViewManager screens = new AppBuilder().accountFile(file).mapboxToken("pk.test")
          .buildContent();
      Container login = visibleScreen(screens);
      fields(login, JTextField.class).get(0).setText("alice");
      fields(login, JPasswordField.class).get(0).setText("testpassword123");
      click(login, "Log in");
      Container home = visibleScreen(screens);
      JXMapViewer viewer = fields(home, JXMapViewer.class).get(0);
      viewer.setSize(800, 600);
      assertTrue(hasSavedMarker(viewer, own.getCoordinate()));
      assertTrue(hasSavedMarker(viewer, publicPin.getCoordinate()));
      assertFalse(hasSavedMarker(viewer, restricted.getCoordinate()));
      javax.swing.JComboBox filter = fields(home, javax.swing.JComboBox.class).stream()
          .filter(box -> "Pin filter".equals(box.getAccessibleContext().getAccessibleName()))
          .findFirst().orElseThrow();
      assertTrue(filter.isVisible());
      filter.setSelectedItem(use_case.filter_pins.PinFilter.OWN);
      assertTrue(hasSavedMarker(viewer, own.getCoordinate()));
      assertFalse(hasSavedMarker(viewer, publicPin.getCoordinate()));
      filter.setSelectedItem(use_case.filter_pins.PinFilter.PUBLIC);
      assertFalse(hasSavedMarker(viewer, own.getCoordinate()));
      assertTrue(hasSavedMarker(viewer, publicPin.getCoordinate()));
      assertFalse(hasSavedMarker(viewer, restricted.getCoordinate()));
      filter.setSelectedItem(use_case.filter_pins.PinFilter.FRIENDS);
      assertFalse(hasSavedMarker(viewer, own.getCoordinate()));
      assertFalse(hasSavedMarker(viewer, publicPin.getCoordinate()));
      filter.setSelectedItem(use_case.filter_pins.PinFilter.ALL);
      assertTrue(hasSavedMarker(viewer, own.getCoordinate()));
      assertTrue(hasSavedMarker(viewer, publicPin.getCoordinate()));
      click(home, "Log Out");
      assertEquals(use_case.filter_pins.PinFilter.ALL, filter.getSelectedItem());
      assertTrue(filter.isVisible());
      assertFalse(hasSavedMarker(viewer, own.getCoordinate()));
      assertFalse(hasSavedMarker(viewer, publicPin.getCoordinate()));
    });
  }

  /** Real reader selection validates length, carries metadata, and saves through the final form. */
  @Test
  void readerSelectionCompletesThePinFlow() throws Exception {
    Path file = directory.resolve("reader-create.json");
    data_access.JsonUserDataAccessObject accounts = new data_access.JsonUserDataAccessObject(file);
    accounts.save(new entity.CommonUserFactory().create("reader",
        new data_access.Pbkdf2PasswordHasher().hash("testpassword123")));
    entity.Book book = new entity.Book("Selected title", "Selected author", 2020, "book-id");
    book.setText("word ".repeat(251));
    use_case.lookup_book.LookUpBookDataAccessInterface provider =
        new use_case.lookup_book.LookUpBookDataAccessInterface() {
      /** Returns a known book without internet access. */
      public List<entity.Book> searchByTitle(String query) {
        return List.of(book);
      }

      /** Returns the text used by both the reader and selection validator. */
      public entity.Book getById(String id) {
        return book;
      }
    };
    ViewManager[] screens = new ViewManager[1];
    view.BookSelectionPanel[] library = new view.BookSelectionPanel[1];
    Container[] home = new Container[1];
    SwingUtilities.invokeAndWait(() -> {
      screens[0] = new AppBuilder().accountFile(file).mapboxToken("pk.test")
          .libraryFactory(() -> provider).buildContent();
      Container login = visibleScreen(screens[0]);
      fields(login, JTextField.class).get(0).setText("reader");
      fields(login, JPasswordField.class).get(0).setText("testpassword123");
      click(login, "Log in");
      home[0] = visibleScreen(screens[0]);
      click(home[0], "Add Pin");
      selectMapCenter(fields(home[0], JXMapViewer.class).get(0));
      click(home[0], "Continue");
      library[0] = (view.BookSelectionPanel) visibleScreen(screens[0]);
      fields(library[0], JTextField.class).get(0).setText("Selected title");
      click(library[0], "Search");
    });
    awaitUi(() -> fields(library[0], javax.swing.JList.class).get(0).getModel().getSize() > 0);
    SwingUtilities.invokeAndWait(() -> {
      fields(library[0], javax.swing.JList.class).get(0).setSelectedIndex(0);
      click(library[0], "Open");
    });
    awaitUi(() -> fields(library[0], JTextArea.class).stream()
        .anyMatch(area -> book.getText().equals(area.getText())));
    SwingUtilities.invokeAndWait(() -> {
      fields(library[0], JTextArea.class).get(0).selectAll();
      click(library[0], "Select passage");
    });
    awaitUi(() -> fields(library[0], JLabel.class).stream()
        .anyMatch(label -> label.getText().contains("limit is 250")));
    SwingUtilities.invokeAndWait(() -> {
      assertSame(library[0], visibleScreen(screens[0]));
      fields(library[0], JTextArea.class).get(0).select(0, 9);
      click(library[0], "Select passage");
    });
    awaitUi(() -> visibleScreen(screens[0]) == home[0]);
    SwingUtilities.invokeAndWait(() -> {
      PinDetailsPanel details = fields(home[0], PinDetailsPanel.class).get(0);
      assertTrue(details.isVisible());
      fields(details, JRadioButton.class).stream()
          .filter(button -> button.getText().startsWith("Public"))
          .findFirst().orElseThrow().doClick(0);
      click(details, "Create Pin");
    });
    entity.Pin saved = new data_access.JsonUserDataAccessObject(file).get("reader").getPins()
        .get(0);
    assertEquals("Selected title", saved.getPassage().getBook().getTitle());
    assertEquals("Selected author", saved.getPassage().getBook().getAuthor());
    assertEquals("word word", saved.getPassage().getText());
    assertTrue(saved.isVisible());
  }

  /** Waits for background reader work while assertions remain on the Swing thread. */
  private static void awaitUi(java.util.function.BooleanSupplier ready) throws Exception {
    long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
    boolean[] complete = {false};
    do {
      SwingUtilities.invokeAndWait(() -> complete[0] = ready.getAsBoolean());
      if (complete[0]) {
        return;
      }
      Thread.sleep(10);
    } while (System.nanoTime() < deadline);
    fail("Reader did not reach the expected state");
  }

  /** A normalized library result completes creation and appears in shared profile/map data. */
  @Test
  void completedPassageCanSaveAndAnOldCompletionCannotReviveTheDraft() throws Exception {
    Path file = directory.resolve("create-ui.json");
    data_access.JsonUserDataAccessObject accounts = new data_access.JsonUserDataAccessObject(file);
    accounts.save(new entity.CommonUserFactory().create("creator",
        new data_access.Pbkdf2PasswordHasher().hash("testpassword123")));
    SwingUtilities.invokeAndWait(() -> {
      ViewManager screens = new AppBuilder().accountFile(file).mapboxToken("pk.test")
          .buildContent();
      Container login = visibleScreen(screens);
      fields(login, JTextField.class).get(0).setText("creator");
      fields(login, JPasswordField.class).get(0).setText("testpassword123");
      click(login, "Log in");
      Container home = visibleScreen(screens);
      JXMapViewer viewer = fields(home, JXMapViewer.class).get(0);
      click(home, "Add Pin");
      selectMapCenter(viewer);
      click(home, "Continue");
      view.BookSelectionPanel library = (view.BookSelectionPanel) visibleScreen(screens);
      var stale = library.passageSelectionHandler();
      click(library, "Cancel Add Pin");
      click(home, "Add Pin");
      selectMapCenter(viewer);
      click(home, "Continue");
      stale.accept(new use_case.pin_details.SelectedPassage("Old book", "Author", "Old passage"));
      assertSame(library, visibleScreen(screens));
      library.passageSelectionHandler().accept(
          new use_case.pin_details.SelectedPassage("Selected book", "Author", "Selected passage"));
      assertSame(home, visibleScreen(screens));
      PinDetailsPanel details = fields(home, PinDetailsPanel.class).get(0);
      assertTrue(details.isVisible());
      JTextArea thoughts = fields(details, JTextArea.class).stream()
          .filter(JTextArea::isEditable).findFirst().orElseThrow();
      thoughts.setText("My thoughts");
      fields(details, JRadioButton.class).stream()
          .filter(b -> b.getText().startsWith("Friends only"))
          .findFirst().orElseThrow().doClick(0);
      click(details, "Back");
      assertSame(library, visibleScreen(screens));
      library.passageSelectionHandler().accept(
          new use_case.pin_details.SelectedPassage("Selected book", "Author", "Selected passage"));
      assertEquals("My thoughts", thoughts.getText());
      click(details, "Create Pin");
      assertFalse(details.isVisible());
      var stored = new data_access.JsonUserDataAccessObject(file).get("creator").getPins();
      assertEquals(1, stored.size());
      assertEquals("Selected book", stored.get(0).getPassage().getBook().getTitle());
      assertEquals("My thoughts", stored.get(0).getDescription());
      assertFalse(stored.get(0).isVisible());
      assertTrue(hasSavedMarker(viewer, stored.get(0).getCoordinate()));
      click(home, "Profile");
      Container profile = visibleScreen(screens);
      assertTrue(fields(profile, javax.swing.JList.class).stream().anyMatch(list ->
          list.getModel().getSize() == 1
              && list.getModel().getElementAt(0) instanceof entity.Pin.PinData));
    });
  }

  /** Failed saves leave the actual details form open with its passage and entered fields. */
  @Test
  void storageErrorKeepsDetailsAvailableForRetry() throws Exception {
    Path file = directory.resolve("retry-ui.json");
    var accounts = new data_access.JsonUserDataAccessObject(file);
    accounts.save(new entity.CommonUserFactory().create("retryuser",
        new data_access.Pbkdf2PasswordHasher().hash("testpassword123")));
    ViewManager[] screens = new ViewManager[1];
    SwingUtilities.invokeAndWait(() -> {
      screens[0] = new AppBuilder().accountFile(file).mapboxToken("pk.test").buildContent();
      Container login = visibleScreen(screens[0]);
      fields(login, JTextField.class).get(0).setText("retryuser");
      fields(login, JPasswordField.class).get(0).setText("testpassword123");
      click(login, "Log in");
      Container home = visibleScreen(screens[0]);
      click(home, "Add Pin");
      selectMapCenter(fields(home, JXMapViewer.class).get(0));
      click(home, "Continue");
      ((view.BookSelectionPanel) visibleScreen(screens[0])).passageSelectionHandler().accept(
          new use_case.pin_details.SelectedPassage("Title", "Author", "Passage"));
    });
    java.nio.file.Files.delete(file);
    java.nio.file.Files.createDirectory(file);
    java.nio.file.Files.writeString(file.resolve("block"), "cannot replace");
    SwingUtilities.invokeAndWait(() -> {
      Container home = visibleScreen(screens[0]);
      PinDetailsPanel details = fields(home, PinDetailsPanel.class).get(0);
      JTextArea thoughts = fields(details, JTextArea.class).stream()
          .filter(JTextArea::isEditable).findFirst().orElseThrow();
      thoughts.setText("Keep after failure");
      fields(details, JRadioButton.class).get(0).doClick(0);
      click(details, "Create Pin");
      assertTrue(details.isVisible());
      assertEquals("Keep after failure", thoughts.getText());
      assertTrue(fields(details, JRadioButton.class).get(0).isSelected());
      assertTrue(fields(details, JLabel.class).stream().anyMatch(label ->
          label.getText() != null && label.getText().contains("Could not save")));
    });
  }

  /** Renders overlays alone so marker assertions never fetch external map imagery. */
  private static boolean hasSavedMarker(JXMapViewer viewer, entity.Coordinate coordinate) {
    java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
        800, 600, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D graphics = image.createGraphics();
    viewer.getOverlayPainter().paint(graphics, viewer, 800, 600);
    graphics.dispose();
    java.awt.geom.Point2D point = viewer.convertGeoPositionToPoint(
        new org.jxmapviewer.viewer.GeoPosition(coordinate.getLatitude(),
            coordinate.getLongitude()));
    int x = (int) Math.round(point.getX()) + 6;
    int y = (int) Math.round(point.getY()) - 14;
    return (image.getRGB(x, y) >>> 24) != 0;
  }

  /** Counts draft markers through the composed saved/draft map layers. */
  private static int draftMarkerCount(org.jxmapviewer.painter.Painter<?> painter) {
    if (painter instanceof WaypointPainter<?>) {
      return ((WaypointPainter<?>) painter).getWaypoints().size();
    }
    if (painter instanceof org.jxmapviewer.painter.CompoundPainter<?>) {
      int count = 0;
      for (org.jxmapviewer.painter.Painter<?> child
          : ((org.jxmapviewer.painter.CompoundPainter<?>) painter).getPainters()) {
        count += draftMarkerCount(child);
      }
      return count;
    }
    return 0;
  }

    /**
   * Selects the visible map center without painting or fetching tiles.
   *
   * @param viewer interactive map
   */
  private static void selectMapCenter(JXMapViewer viewer) {
    viewer.setSize(800, 600);
    viewer.dispatchEvent(new MouseEvent(viewer, MouseEvent.MOUSE_PRESSED, 0,
        InputEvent.BUTTON1_DOWN_MASK, 400, 300, 1, false, MouseEvent.BUTTON1));
    viewer.dispatchEvent(new MouseEvent(viewer, MouseEvent.MOUSE_RELEASED, 1,
        0, 400, 300, 1, false, MouseEvent.BUTTON1));
  }

    /**
   * Finds the card currently selected by navigation.
   *
   * @param screens navigation container
   * @return visible card
   */
  private static Container visibleScreen(ViewManager screens) {
    for (Component child : screens.getComponents()) {
      if (child.isVisible()) {
        return (Container) child;
      }
    }
    throw new AssertionError("No visible screen");
  }

    /**
   * Clicks a button inside one screen.
   *
   * @param root screen to inspect
   * @param text button label
   */
  private static void click(Container root, String text) {
    JButton button = fields(root, JButton.class).stream()
        .filter(candidate -> text.equals(candidate.getText())).findFirst().orElseThrow();
    button.doClick(0);
  }

    /**
   * Collects controls in component order.
   *
   * @param root container to inspect
   * @param type control class
   * @param <T> requested component type
   * @return matching controls
   */
  private static <T> List<T> fields(Container root, Class<T> type) {
    List<T> result = new ArrayList<>();
    for (Component child : root.getComponents()) {
      if (type.isInstance(child)) {
        result.add(type.cast(child));
      }
      if (child instanceof Container) {
        result.addAll(fields((Container) child, type));
      }
    }
    return result;
  }
}
