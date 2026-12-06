package use_case.lookup_book;

/** Output boundary through which the look up book use case reports its result. */
public interface LookUpBookOutputBoundary {
    /** Presents the successful look up book result. */
    void prepareSuccessView(LookUpBookOutputData outputData);

    /** Presents the look up book failure message. */
    void prepareFailView(String error);

    /** Presents the opened book in the reader. */
    void prepareReaderView(LookUpBookReaderData readerData);

    /** Presents a message explaining why the book could not be opened. */
    void prepareOpenFailView(String error);
}
