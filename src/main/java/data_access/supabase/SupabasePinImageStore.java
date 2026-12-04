package data_access.supabase;

import data_access.LocalPinImageStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import use_case.pin_image.PinImageStorage;

/**
 * Stores validated photos in a private bucket; references remain stable across computers.
 */
public final class SupabasePinImageStore implements PinImageStorage {
    private static final String PREFIX = "supabase:pin-images/";
    private final SupabaseHttp http;
    private final SupabaseSession session;

    /**
     * Shares the signed-in user's authenticated transport.
     */
    public SupabasePinImageStore(SupabaseHttp http, SupabaseSession session) {
        this.http = http;
        this.session = session;
    }

    /**
     * Validates a bounded local image, uploads its exact bytes, then removes the staging copy.
     */
    @Override
    public String store(String source) {
        Path directory = null;
        String staged = null;
        String reference = null;
        LocalPinImageStore staging = null;
        try {
            final String owner = session.userId();
            directory = Files.createTempDirectory("pin-upload-");
            staging = new LocalPinImageStore(directory);
            staged = staging.store(source);
            String suffix = staged.endsWith(".png") ? ".png" : ".jpg";
            String object = owner + "/pin-" + UUID.randomUUID() + suffix;
            reference = PREFIX + object;
            http.upload("/storage/v1/object/pin-images/" + object,
                Files.readAllBytes(Path.of(staged)),
                    suffix.equals(".png") ? "image/png" : "image/jpeg", session.token());
            return reference;
        } catch (java.io.IOException | RuntimeException exception) {
            if (reference != null) {
                discard(reference);
            }
            throw new IllegalStateException("Could not upload the selected photo", exception);
        } finally {
            if (staged != null) {
                staging.discard(staged);
            }
            if (directory != null) {
                try {
                    Files.deleteIfExists(directory);
                } catch (java.io.IOException ignored) {
                    // Best-effort cleanup: nothing more can be done if deletion fails.
                }
            }
        }
    }

    /**
     * Downloads only through authenticated storage; visibility is rechecked on every request.
     */
    public byte[] read(String reference) {
        String object = objectName(reference);
        return http.download("/storage/v1/object/authenticated/pin-images/" + object,
            session.token());
    }

    /**
     * Removes owned, unreferenced objects after failed saves or completed deletion.
     */
    @Override
    public void discard(String reference) {
        try {
            String object = objectName(reference);
            if (!object.startsWith(session.userId() + "/")) {
                return;
            }
            http.request("DELETE", "/storage/v1/object/pin-images",
                    Map.of("prefixes", List.of(object)), session.token());
        } catch (RuntimeException ignored) {
            // Cleanup must not undo a completed pin operation or delete a local source image.
        }
    }

    /**
     * Accepts only generated managed references, never URLs or arbitrary filesystem paths.
     */
    private static String objectName(String reference) {
        if (reference == null || !reference.startsWith(PREFIX)) {
            throw new IllegalStateException("Photo is not stored online");
        }
        String object = reference.substring(PREFIX.length());
        if (!object.matches("[0-9a-fA-F-]{36}/pin-[0-9a-fA-F-]{36}\\.(png|jpg)")) {
            throw new IllegalStateException("Invalid photo reference");
        }
        return object;
    }
}
