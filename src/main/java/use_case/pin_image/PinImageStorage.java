package use_case.pin_image;

/**
 * Owns durable photo copies independently of the pin use cases.
 */
public interface PinImageStorage {
    /**
     * Validates and copies a selected image; returns the managed reference.
     *
     * @throws IllegalStateException if the image cannot be stored
     */
    String store(String source);

    /**
     * Best-effort removal of a managed copy; must never delete a user's original file.
     */
    void discard(String reference);
}
