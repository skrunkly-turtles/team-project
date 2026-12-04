package use_case.select_location;

/**
 * Snapshot of temporary selection state.
 */
public record SelectLocationOutputData(Stage stage, SelectedLocation location, String error) {
    /**
     * Stages of selecting a location before book selection.
     */
    public enum Stage {
        INACTIVE, SELECTING, CONFIRMED
    }

    /**
     * Creates a result for presentation.
     *
     * @param stage    current creation stage
     * @param location selected location, or null
     * @param error    validation message, empty on success
     */
    public SelectLocationOutputData {
    }

        /**
     * Returns the current stage.
     *
     * @return current stage
     */
    @Override
    public Stage stage() {
        return stage;
    }

        /**
     * Returns the immutable selected location, or null.
     *
     * @return immutable selected location, or null
     */
    @Override
    public SelectedLocation location() {
        return location;
    }

        /**
     * Returns the validation message.
     *
     * @return validation message
     */
    @Override
    public String error() {
        return error;
    }
}
