package view;

import interface_adapter.ViewManagerModel;
import java.awt.CardLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Replaces one Swing screen with another when the view manager model changes.
 */
public final class ViewManager extends JPanel implements PropertyChangeListener {
    private final CardLayout cards = new CardLayout();

    /**
     * Connects a CardLayout to the observable navigation model.
     */
    public ViewManager(ViewManagerModel viewManager) {
        setLayout(cards);
        viewManager.addPropertyChangeListener(this);
    }

    /**
     * Displays the named screen when navigation changes, always on the Swing thread.
     */
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        String viewName = (String) event.getNewValue();
        if (SwingUtilities.isEventDispatchThread()) {
            cards.show(this, viewName);
        } else {
            // controllers run on background threads
            SwingUtilities.invokeLater(() -> cards.show(this, viewName));
        }
    }
}
