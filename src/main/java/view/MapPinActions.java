package view;

import entity.Pin.PinData;
import interface_adapter.delete_pin.DeletePinController;
import interface_adapter.edit_pin.EditPinController;
import interface_adapter.edit_pin.EditPinViewModel;
import java.awt.Component;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.swing.JOptionPane;

/**
 * Reuses profile pin dialogs and use cases from a map entry point.
 */
public final class MapPinActions {
    /**
     * Displays details with optional owner-only actions.
     */
    @FunctionalInterface
    interface DetailsOpener {
        /**
         * Opens the details and supplies actions only when the viewer owns the pin.
         */
        void show(PinData pin, Runnable edit, Runnable delete);
    }

    private java.util.function.Function<String, java.awt.image.BufferedImage> photoReader =
            PinDetailsDialogue::localPhoto;

    /**
     * Supplies the same authenticated photo reader used by the profile.
     */
    public void setPhotoReader(java.util.function.Function<String,
        java.awt.image.BufferedImage> reader) {
        photoReader = java.util.Objects.requireNonNull(reader);
    }

    private final Supplier<String> username;
    private final DetailsOpener details;
    private final Consumer<PinData> edit;
    private final Predicate<PinData> confirmDelete;
    private final DeletePinController delete;
    private final Consumer<String> feedback;

    /**
     * Connects map actions to the same edit/delete implementations used by the profile.
     *
     * @param parent           map screen for modal dialogs
     * @param username         current authenticated username
     * @param editController   shared edit input adapter
     * @param editModel        shared edit result state
     * @param deleteController shared delete input adapter
     * @param feedback         displays action errors and confirmations on the map
     */
    public MapPinActions(Component parent, Supplier<String> username,
                         EditPinController editController, EditPinViewModel editModel,
                         DeletePinController deleteController, Consumer<String> feedback) {
        PinEditDialog editor = new PinEditDialog(editController);
        this.username = username;
        this.details = (pin, onEdit, onDelete) ->
            PinDetailsDialogue.show(parent, pin, onEdit, onDelete, photoReader);
        this.edit = pin -> editor.open(parent, pin);
        this.confirmDelete = pin -> JOptionPane.showConfirmDialog(parent,
                "Delete Pin #" + pin.id() + "? This cannot be undone.", "Delete pin",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
        this.delete = deleteController;
        this.feedback = feedback;
        editModel.addPropertyChangeListener(event -> editor.onResult(editModel.getState()));
    }

    /**
     * Supplies dialog substitutes for checking owner actions without displaying native windows.
     */
    MapPinActions(Supplier<String> username, DetailsOpener details, Consumer<PinData> edit,
                  Predicate<PinData> confirmDelete, DeletePinController delete,
                      Consumer<String> feedback) {
        this.username = username;
        this.details = details;
        this.edit = edit;
        this.confirmDelete = confirmDelete;
        this.delete = delete;
        this.feedback = feedback;
    }

    /**
     * Chooses a pin when markers overlap, so every pin remains reachable.
     *
     * @param parent     map screen hosting the choice
     * @param candidates accessible pins at the clicked location
     */
    public void choose(Component parent, List<PinData> candidates) {
        if (candidates.isEmpty()) {
            return;
        }
        if (candidates.size() == 1) {
            open(candidates.get(0));
            return;
        }
        String[] labels = candidates.stream().map(pin -> "@" + pin.owner() + " — Pin #" + pin.id())
                .toArray(String[]::new);
        Object chosen = JOptionPane.showInputDialog(parent, "Choose a pin at this location:",
                "Pins", JOptionPane.PLAIN_MESSAGE, null, labels, labels[0]);
        if (chosen != null) {
            for (int index = 0; index < labels.length; index++) {
                if (labels[index].equals(chosen)) {
                    open(candidates.get(index));
                    return;
                }
            }
        }
    }

    /**
     * Opens shared pin details and offers edit/delete only for the current owner.
     *
     * @param pin accessible pin selected on the map
     */
    public void open(PinData pin) {
        if (username.get() == null) {
            return;
        }
        if (pin.coordinate() == null || pin.passage() == null || pin.passage().getBook() == null) {
            feedback.accept("This pin is missing location or passage information.");
            return;
        }
        boolean mine = pin.owner().equals(username.get());
        details.show(pin, mine ? () -> {
            if (pin.owner().equals(username.get())) {
                edit.accept(pin);
            }
        } : null, mine ? () -> {
            if (pin.owner().equals(username.get()) && confirmDelete.test(pin)) {
                delete.execute(pin.id());
            }
        } : null);
    }
}
