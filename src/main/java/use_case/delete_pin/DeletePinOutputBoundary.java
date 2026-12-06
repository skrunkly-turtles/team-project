package use_case.delete_pin;

/** Output boundary through which the delete pin use case reports its result. */
public interface DeletePinOutputBoundary {
    /** Presents the successful delete pin result. */
    void prepareSuccessView(DeletePinOutputData output, String message);

    /** Presents the delete pin failure message. */
    void prepareFailureView(String message);
}