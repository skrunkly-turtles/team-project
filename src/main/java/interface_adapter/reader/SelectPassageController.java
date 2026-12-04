package interface_adapter.reader;

import use_case.select_passage.SelectPassageInputBoundary;
import use_case.select_passage.SelectPassageInputData;

/** Controller that passes select passage requests from the view to the use case. */
public class SelectPassageController {
    private final SelectPassageInputBoundary interactor;

    /** Creates the controller for the select passage use case. */
    public SelectPassageController(SelectPassageInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Runs the select passage use case. */
    public void execute(String bookId, int start, int end) {
        interactor.execute(new SelectPassageInputData(bookId, start, end));
    }
}
