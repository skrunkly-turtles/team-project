package interface_adapter.reader;

import interface_adapter.ViewModel;
import use_case.select_passage.SelectPassageOutputBoundary;
import use_case.select_passage.SelectPassageOutputData;

/** Presenter that turns the select passage result into view state. */
public class SelectPassagePresenter implements SelectPassageOutputBoundary {
    private final ViewModel<ReaderState> readerViewModel;

    /** Creates the presenter that updates the select passage view model. */
    public SelectPassagePresenter(ViewModel<ReaderState> readerViewModel) {
        this.readerViewModel = readerViewModel;
    }

    @Override
    public void prepareSuccessView(SelectPassageOutputData outputData) {
        readerViewModel.setState(readerViewModel.getState()
                .withSavedPassage(outputData.start(), outputData.end(),
                        "Passage saved (" + outputData.wordCount() + " words)"));
    }

    @Override
    public void prepareFailView(String error) {
        readerViewModel.setState(readerViewModel.getState().withMessage(error));
    }
}
