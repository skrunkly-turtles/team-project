package use_case.edit_pin;

/** Output boundary through which the edit pin use case reports its result. */
public interface EditPinOutputBoundary {
    /** Presents the successful edit pin result. */
    void prepareSuccessView(EditPinOutputData output, String message);

    /** Presents the edit pin failure message. */
    void prepareFailureView(String message);
}