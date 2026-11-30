package interface_adapter.reader;

import use_case.lookup.SearchInBookOutputBoundary;
import use_case.lookup.SearchInBookOutputData;
import interface_adapter.ViewModel;

public class SearchInBookPresenter implements SearchInBookOutputBoundary {
    private final ViewModel<ReaderState> readerViewModel;

    public SearchInBookPresenter(ViewModel<ReaderState> readerViewModel) {
        this.readerViewModel = readerViewModel;
    }

    @Override
    public void prepareSuccessView(SearchInBookOutputData outputData) {
        readerViewModel.setState(readerViewModel.getState().withSearchResults(
                outputData.getMatchStarts(), outputData.getMatchLength(), outputData.getSnippets()));
    }

    @Override
    public void prepareFailView(String error) {
        readerViewModel.setState(readerViewModel.getState().withNoMatches(error));
    }
}
