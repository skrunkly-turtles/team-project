package use_case.delete_pin;

/**
 * Identifies which pin the signed-in user wants to delete.
 */
public record DeletePinInputData(int pinId) {
    /**
     * Creates a request without including an untrusted owner username.
     */
    public DeletePinInputData {
    }
}