package interface_adapter.password_recovery;

/**
 * Non-sensitive information displayed by the password recovery screen.
 */
public record PasswordRecoveryState(String message, boolean finished) {
}
