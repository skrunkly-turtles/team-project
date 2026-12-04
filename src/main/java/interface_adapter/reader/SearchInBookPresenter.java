package interface_adapter.reader;

import interface_adapter.ViewModel;
import use_case.lookup.SearchInBookOutputBoundary;
import use_case.lookup.SearchInBookOutputData;

/** Presenter that turns the search in book result into view state. */
public class SearchInBookPresenter implements SearchInBookOutputBoundary {
    private final ViewModel<ReaderState> readerViewModel;

    /** Creates the presenter that updates the search in book view model. */
    public SearchInBookPresenter(ViewModel<ReaderState> readerViewModel) {
        this.readerViewModel = readerViewModel;
    }

    @Override
    public void prepareSuccessView(SearchInBookOutputData outputData) {
        readerViewModel.setState(readerViewModel.getState().withSearchResults(
                outputData.matchStarts(), outputData.matchLength(), outputData.snippets()));
    }

    @Override
    public void prepareFailView(String error) {
        readerViewModel.setState(readerViewModel.getState().withNoMatches(error));
    }
}
