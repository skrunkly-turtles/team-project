package interface_adapter.reader;

import use_case.search_in_book.SearchInBookInputBoundary;
import use_case.search_in_book.SearchInBookInputData;

/** Controller that passes search in book requests from the view to the use case. */
public class SearchInBookController {
    private final SearchInBookInputBoundary interactor;

    /** Creates the controller for the search in book use case. */
    public SearchInBookController(SearchInBookInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Runs the search in book use case. */
    public void execute(String bookText, String query) {
        interactor.execute(new SearchInBookInputData(bookText, query));
    }
}
