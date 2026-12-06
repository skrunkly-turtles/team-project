package use_case.select_location;

/**
 * Immutable coordinates carried between pin-creation steps.
 */
public record SelectedLocation(double latitude, double longitude) {
    /**
     * Stores a validated location passed by the selection use case.
     *
     * @param latitude  latitude in degrees
     * @param longitude longitude in degrees
     */
    public SelectedLocation {
    }

        /**
     * Returns the latitude in degrees.
     *
     * @return latitude in degrees
     */
    @Override
    public double latitude() {
        return latitude;
    }

        /**
     * Returns the longitude in degrees.
     *
     * @return longitude in degrees
     */
    @Override
    public double longitude() {
        return longitude;
    }
}
