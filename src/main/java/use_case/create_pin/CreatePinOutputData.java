package use_case.create_pin;

/**
 * Identifies the saved pin without exposing mutable account data.
 */
public record CreatePinOutputData(String username, int pinId) {
}
