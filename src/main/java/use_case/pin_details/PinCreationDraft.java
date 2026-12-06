package use_case.pin_details;

import use_case.select_location.SelectedLocation;

/**
 * Immutable, unsaved pin details; never writes or mutates a Pin entity.
 */
public record PinCreationDraft(SelectedLocation location, SelectedPassage passage, String thoughts,
    String imagePath,
                               Visibility visibility) {
    /**
     * Audience choices to map to the shared pin representation when saving.
     */
    public enum Visibility {
        PUBLIC, FRIENDS_ONLY;

        /**
         * Maps the audience to the shared Pin.visible flag: false means friends-only.
         */
        public boolean isPublic() {
            return this == PUBLIC;
        }
    }

    /**
     * Captures temporary creation data.
     *
     * @param location   chosen geographic position
     * @param thoughts   optional user text
     * @param imagePath  optional local image reference, not uploaded or persisted
     * @param visibility selected audience, or null until chosen
     */
    public PinCreationDraft(SelectedLocation location, String thoughts, String imagePath,
        Visibility visibility) {
        this(location, null, thoughts, imagePath, visibility);
    }

    /**
     * Captures the selected book/passage alongside the remaining unsaved fields.
     *
     * @param location   confirmed location
     * @param passage    selected source metadata/text, or null before library completion
     * @param thoughts   optional user text
     * @param imagePath  optional local image reference
     * @param visibility selected audience, or null
     */
    public PinCreationDraft {
    }

        /**
     * Returns the selected location.
     *
     * @return selected location
     */
    @Override
    public SelectedLocation location() {
        return location;
    }

        /**
     * Returns the selected book and passage, or null.
     *
     * @return selected book and passage, or null
     */
    @Override
    public SelectedPassage passage() {
        return passage;
    }

        /**
     * Returns optional thoughts.
     *
     * @return optional thoughts
     */
    @Override
    public String thoughts() {
        return thoughts;
    }

        /**
     * Returns optional local image reference.
     *
     * @return optional local image reference
     */
    @Override
    public String imagePath() {
        return imagePath;
    }

        /**
     * Returns the chosen audience, or null.
     *
     * @return chosen audience, or null
     */
    @Override
    public Visibility visibility() {
        return visibility;
    }
}
