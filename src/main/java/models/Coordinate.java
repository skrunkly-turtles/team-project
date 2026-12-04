package models;

/** A geographic position given by its longitude and latitude. */
public class Coordinate {
    double longitude;
    double latitude;

    /** Creates a new coordinate. */
    public Coordinate(double longitude, double latitude) {
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }
}
