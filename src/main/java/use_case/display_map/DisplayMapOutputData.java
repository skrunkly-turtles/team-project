package use_case.display_map;

/**
 * Immutable, provider-independent result of opening the home map.
 */
public record DisplayMapOutputData(double latitude, double longitude, int zoom) {
    /**
     * Stores a geographic viewport without UI or provider objects.
     *
     * @param latitude  center latitude in degrees
     * @param longitude center longitude in degrees
     * @param zoom      conventional slippy-map zoom, increasing with detail
     */
    public DisplayMapOutputData {
    }

        /**
     * Returns the center latitude in degrees.
     *
     * @return center latitude in degrees
     */
    @Override
    public double latitude() {
        return latitude;
    }

        /**
     * Returns the center longitude in degrees.
     *
     * @return center longitude in degrees
     */
    @Override
    public double longitude() {
        return longitude;
    }

        /**
     * Returns the conventional geographic zoom level.
     *
     * @return conventional geographic zoom level
     */
    @Override
    public int zoom() {
        return zoom;
    }
}
