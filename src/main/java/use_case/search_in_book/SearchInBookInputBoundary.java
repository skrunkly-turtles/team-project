package use_case.search_in_book;

/** Input boundary for the search in book use case. */
public interface SearchInBookInputBoundary {
    /** Runs the search in book use case. */
    void execute(SearchInBookInputData inputData);
}
