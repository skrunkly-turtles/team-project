package use_case.pin_details;

/**
 * Snapshot of the details screen's draft and navigation stage.
 */
public record PinDetailsOutputData(PinCreationDraft draft, Stage stage) {
    /**
     * Navigation stages of the details preview.
     */
    public enum Stage {
        EDITING, BACK, CANCELLED
    }

    /**
     * Creates a presentation result.
     *
     * @param draft current immutable draft, or null after cancellation
     * @param stage navigation stage
     */
    public PinDetailsOutputData {
    }

        /**
     * Returns the current draft, or null.
     *
     * @return current draft, or null
     */
    @Override
    public PinCreationDraft draft() {
        return draft;
    }

        /**
     * Returns the current navigation stage.
     *
     * @return current navigation stage
     */
    @Override
    public Stage stage() {
        return stage;
    }
}
