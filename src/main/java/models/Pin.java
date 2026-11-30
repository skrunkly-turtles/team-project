package models;

public class Pin {
    int id; // The name of the pin
    String owner;
    Coordinate coordinate;
    Passage passage;
    String description;
    boolean visible = true;
    String imagePath; // Optional managed local photo; absent in older saved pins.

    // Different constructors, that's all
    public Pin(int id, String owner, Coordinate coordinate, Passage passage, String description, boolean visible) {
        this(id, owner, coordinate, passage, description, visible, null);
    }

    /** Creates a finalized pin including its optional managed photo reference. */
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

    public Pin(int id, String owner, Coordinate coordinate, Passage passage, String description) {
        this.id = id;
        this.owner = owner;
        this.coordinate = coordinate;
        this.passage = passage;
        this.description = description;
    }

    public void setVisible(boolean visible){
        this.visible = visible;
    }

    public String getDescription(){
        return description;
    }
    public int getId() { return id; }
    public String getOwner() { return owner; }
    public Coordinate getCoordinate() { return coordinate; }
    public Passage getPassage() { return passage; }
    public boolean isVisible() { return visible; }
    /** @return the optional managed photo, or null for pins without a photo */
    public String getImagePath() { return imagePath; }

    public record PinData(int id, String owner, Coordinate coordinate, Passage passage, String description,
                          boolean visible, String imagePath) {
        /** Keeps callers and older pins without photos compatible. */
        public PinData(int id, String owner, Coordinate coordinate, Passage passage, String description,
                       boolean visible) {
            this(id, owner, coordinate, passage, description, visible, null);
        }
    }

}
