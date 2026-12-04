package use_case.lookup;

/** Input boundary for the search in book use case. */
public interface SearchInBookInputBoundary {
    /** Runs the search in book use case. */
    void execute(SearchInBookInputData inputData);
}
