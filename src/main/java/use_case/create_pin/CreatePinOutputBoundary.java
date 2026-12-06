package use_case.create_pin;

/**
 * Receives pin creation results.
 */
public interface CreatePinOutputBoundary {
    /**
     * Reports a successfully persisted pin.
     */
    void prepareSuccessView(CreatePinOutputData result);

    /**
     * Reports an error while leaving the draft available for retry.
     */
    void prepareFailureView(String message);
}
