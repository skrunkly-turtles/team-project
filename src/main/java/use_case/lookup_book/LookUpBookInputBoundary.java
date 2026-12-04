package use_case.lookup_book;

/** Input boundary for the look up book use case. */
public interface LookUpBookInputBoundary {
    /** Runs the look up book use case. */
    void execute(LookUpBookInputData lookUpBookInputData);

    /** Opens the book with the given id. */
    void openBook(String bookId);
}
