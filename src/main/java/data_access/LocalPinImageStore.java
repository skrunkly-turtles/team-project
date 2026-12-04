package data_access;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import use_case.pin_image.PinImageStorage;

/**
 * Keeps bounded PNG/JPEG copies next to the local account data.
 * Cloud image storage can implement the same interface.
 */
public final class LocalPinImageStore implements PinImageStorage {
    private static final int MAX_BYTES = 10 * 1024 * 1024;
    private final Path directory;

    /**
     * Selects the managed photo directory without creating it until the first save.
     */
    public LocalPinImageStore(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    /**
     * Validates the exact bytes being saved, never trusting a file extension or old preview.
     */
    @Override
    public String store(String source) {
        Path destination = null;
        try {
            byte[] bytes;
            try (var input = Files.newInputStream(Path.of(source))) {
                bytes = input.readNBytes(MAX_BYTES + 1);
            }
            if (bytes.length > MAX_BYTES) {
                throw new IOException("Image exceeds 10 MB.");
            }
            String extension = validate(bytes);
            Files.createDirectories(directory);
            destination = directory.resolve("pin-" + UUID.randomUUID() + extension);
            Files.write(destination, bytes, StandardOpenOption.CREATE_NEW);
            return destination.toString();
        } catch (IOException | IllegalArgumentException exception) {
            if (destination != null) {
                discard(destination.toString());
            }
            throw new IllegalStateException("Could not store the selected photo.", exception);
        }
    }

    /**
     * Decodes a bounded PNG/JPEG so malformed or oversized files are rejected before saving.
     */
    private static String validate(byte[] bytes) throws IOException {
        try (ImageInputStream stream =
            ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw new IOException("Unsupported image.");
            }
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("PNG") && !format.equalsIgnoreCase("JPEG")) {
                    throw new IOException("Unsupported image.");
                }
                reader.setInput(stream, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > 20_000_000) {
                    throw new IOException("Image exceeds 20 million pixels.");
                }
                reader.read(0);
                return format.equalsIgnoreCase("PNG") ? ".png" : ".jpg";
            } finally {
                reader.dispose();
            }
        }
    }

    /**
     * Removes only managed files, preserving original images and references outside this store.
     */
    @Override
    public void discard(String reference) {
        if (reference == null) {
            return;
        }
        try {
            Path file = Path.of(reference).toAbsolutePath().normalize();
            if (directory.equals(file.getParent())
                && file.getFileName().toString().startsWith("pin-")) {
                Files.deleteIfExists(file);
            }
        } catch (IOException | IllegalArgumentException ignored) {
            // Cleanup is best effort; never undo a completed pin operation or delete the source
            // photo.
        }
    }
}
