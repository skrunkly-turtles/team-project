package models;

/** A pin that attaches a book passage and a personal note to a place on the map. */
public class Pin {
    int id; // The name of the pin
    String owner;
    Coordinate coordinate;
    Passage passage;
    String description;
    boolean visible = true;
    String imagePath; // Optional managed local photo; absent in older saved pins.

    // Different constructors, that's all
    /** Creates a new pin. */
    public Pin(int id, String owner, Coordinate coordinate, Passage passage, String description,
        boolean visible) {
        this(id, owner, coordinate, passage, description, visible, null);
    }

    /**
     * Creates a finalized pin including its optional managed photo reference.
     */
    public Pin(int id, String owner, Coordinate coordinate, Passage passage, String description,
               boolean visible, String imagePath) {
        this.id = id;
        this.owner = owner;
        this.coordinate = coordinate;
        this.passage = passage;
        this.description = description;
        this.visible = visible;
        this.imagePath = imagePath;
    }

    /** Creates a new pin. */
    public Pin(int id, String owner, Coordinate coordinate, Passage passage, String description) {
        this.id = id;
        this.owner = owner;
        this.coordinate = coordinate;
        this.passage = passage;
        this.description = description;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public String getDescription() {
        return description;
    }

    public int getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public Passage getPassage() {
        return passage;
    }

    public boolean isVisible() {
        return visible;
    }

        /**
     * Returns the optional managed photo, or null for pins without a photo.
     *
     * @return the optional managed photo, or null for pins without a photo
     */
    public String getImagePath() {
        return imagePath;
    }

    /** Read-only snapshot of a pin, as shown on the map and in the pin lists. */
    public record PinData(int id, String owner, Coordinate coordinate, Passage passage,
        String description,
                          boolean visible, String imagePath) {
        /**
         * Keeps callers and older pins without photos compatible.
         */
        public PinData(int id, String owner, Coordinate coordinate, Passage passage,
            String description,
                       boolean visible) {
            this(id, owner, coordinate, passage, description, visible, null);
        }
    }

}
