package use_case.account_settings;

/** Converts a user-selected JPEG or PNG to a small, safe PNG representation. */
public interface AvatarEncoder {
  String encode(byte[] source);
}
