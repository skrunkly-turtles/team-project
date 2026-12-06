package use_case.account_settings;

/**
 * Converts a user-selected JPEG or PNG to a small, safe PNG representation.
 */
public interface AvatarEncoder {
    /** Validates the image bytes and encodes them as the stored avatar string. */
    String encode(byte[] source);
}
