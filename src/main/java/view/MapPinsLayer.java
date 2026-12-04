package view;

import entity.Coordinate;
import entity.Pin.PinData;
import interface_adapter.read_pins.ReadPinsViewModel;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

/**
 * Paints accessible saved pins and routes deliberate clicks to shared pin actions.
 */
public final class MapPinsLayer implements Painter<JXMapViewer> {
    private List<PinData> pins = List.of();

    /**
     * Observes the shared read-pins output and excludes clicks while creating another pin.
     *
     * @param viewer         interactive map
     * @param model          accessible pin presentation state
     * @param creationActive true while an unsaved pin is in progress
     * @param onOpen         receives every pin at the clicked location, including overlapping
     *     markers
     */
    public MapPinsLayer(JXMapViewer viewer, ReadPinsViewModel model,
                        BooleanSupplier creationActive, Consumer<List<PinData>> onOpen) {
        pins = List.copyOf(model.getState().pins());
        model.addPropertyChangeListener(event -> {
            pins = List.copyOf(model.getState().pins());
            viewer.repaint();
        });
        viewer.addMouseListener(new MouseAdapter() {
            private Point pressed;

            /** Records left-button presses separately from pan gestures. */
            @Override
            public void mousePressed(MouseEvent event) {
                pressed = SwingUtilities.isLeftMouseButton(event) ? event.getPoint() : null;
            }

            /** Opens only marker hits after a click, never after a drag or during Add Pin. */
            @Override
            public void mouseReleased(MouseEvent event) {
                Point start = pressed;
                pressed = null;
                if (start == null || !SwingUtilities.isLeftMouseButton(event)
                        || start.distance(event.getPoint()) > 5 || creationActive.getAsBoolean()) {
                    return;
                }
                List<PinData> hits = new ArrayList<>();
                for (PinData pin : pins) {
                    if (!hasLocation(pin)) {
                        continue;
                    }
                    Point anchor = screenPosition(viewer, pin);
                    if (Math.abs(event.getX() - anchor.x) <= 11
                            && event.getY() >= anchor.y - 25 && event.getY() <= anchor.y + 3) {
                        hits.add(pin);
                    }
                }
                if (!hits.isEmpty()) {
                    onOpen.accept(List.copyOf(hits));
                }
            }
        });
    }

    /**
     * Draws a saved-pin marker at each valid coordinate without requesting map tiles.
     */
    @Override
    public void paint(Graphics2D graphics, JXMapViewer viewer, int width, int height) {
        Graphics2D markers = (Graphics2D) graphics.create();
        try {
            for (PinData pin : pins) {
                if (!hasLocation(pin)) {
                    continue;
                }
                Point anchor = screenPosition(viewer, pin);
                if (anchor.x < -12 || anchor.x > width + 12 || anchor.y < 0
                    || anchor.y > height + 25) {
                    continue;
                }
                markers.setColor(new Color(165, 48, 42));
                markers.fillOval(anchor.x - 9, anchor.y - 24, 18, 18);
                markers.fillPolygon(new int[]{anchor.x - 6, anchor.x + 6, anchor.x},
                        new int[]{anchor.y - 11, anchor.y - 11, anchor.y}, 3);
                markers.setColor(Color.WHITE);
                markers.fillOval(anchor.x - 3, anchor.y - 18, 6, 6);
            }
        } finally {
            markers.dispose();
        }
    }

    /**
     * Checks geographic values before rendering or hit testing a stored pin.
     */
    private static boolean hasLocation(PinData pin) {
        Coordinate coordinate = pin.coordinate();
        return coordinate != null && Double.isFinite(coordinate.getLatitude())
                && Double.isFinite(coordinate.getLongitude())
                    && Math.abs(coordinate.getLatitude()) <= 90
                && Math.abs(coordinate.getLongitude()) <= 180;
    }

    /**
     * Rounds projected coordinates consistently for painting and pointer hit testing.
     */
    private static Point screenPosition(JXMapViewer viewer, PinData pin) {
        java.awt.geom.Point2D projected = viewer.convertGeoPositionToPoint(position(pin));
        return new Point((int) Math.round(projected.getX()), (int) Math.round(projected.getY()));
    }

    /**
     * Converts the shared coordinate order to the widget's geographic position.
     */
    private static GeoPosition position(PinData pin) {
        return new GeoPosition(pin.coordinate().getLatitude(), pin.coordinate().getLongitude());
    }
}
