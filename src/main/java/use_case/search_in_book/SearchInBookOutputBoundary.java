package use_case.search_in_book;

/** Output boundary through which the search in book use case reports its result. */
public interface SearchInBookOutputBoundary {
    /** Presents the successful search in book result. */
    void prepareSuccessView(SearchInBookOutputData outputData);

    /** Presents the search in book failure message. */
    void prepareFailView(String error);
}
