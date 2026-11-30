package interface_adapter.reader;

import use_case.select_passage.SelectPassageInputBoundary;
import use_case.select_passage.SelectPassageInputData;

public class SelectPassageController {
    private final SelectPassageInputBoundary interactor;

    public SelectPassageController(SelectPassageInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String bookId, int start, int end) {
        interactor.execute(new SelectPassageInputData(bookId, start, end));
    }
}
