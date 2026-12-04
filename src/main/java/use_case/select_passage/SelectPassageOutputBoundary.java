package use_case.select_passage;

/** Output boundary through which the select passage use case reports its result. */
public interface SelectPassageOutputBoundary {
    /** Presents the successful select passage result. */
    void prepareSuccessView(SelectPassageOutputData outputData);

    /** Presents the select passage failure message. */
    void prepareFailView(String error);
}
