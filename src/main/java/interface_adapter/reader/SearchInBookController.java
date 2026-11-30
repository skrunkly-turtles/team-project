package interface_adapter.reader;

import use_case.lookup.SearchInBookInputBoundary;
import use_case.lookup.SearchInBookInputData;

public class SearchInBookController {
    private final SearchInBookInputBoundary interactor;

    public SearchInBookController(SearchInBookInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String bookText, String query) {
        interactor.execute(new SearchInBookInputData(bookText, query));
    }
}
