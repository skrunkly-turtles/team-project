package interface_adapter.reader;

import use_case.select_passage.SelectPassageOutputBoundary;
import use_case.select_passage.SelectPassageOutputData;
import interface_adapter.ViewModel;

public class SelectPassagePresenter implements SelectPassageOutputBoundary {
    private final ViewModel<ReaderState> readerViewModel;

    public SelectPassagePresenter(ViewModel<ReaderState> readerViewModel) {
        this.readerViewModel = readerViewModel;
    }

    @Override
    public void prepareSuccessView(SelectPassageOutputData outputData) {
        readerViewModel.setState(readerViewModel.getState()
                .withSavedPassage(outputData.getStart(), outputData.getEnd(),
                        "Passage saved (" + outputData.getWordCount() + " words)"));
    }

    @Override
    public void prepareFailView(String error) {
        readerViewModel.setState(readerViewModel.getState().withMessage(error));
    }
}
