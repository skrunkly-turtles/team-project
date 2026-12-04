package interface_adapter.reader;

import use_case.lookup_book.LookUpBookInputBoundary;
import use_case.lookup_book.LookUpBookInputData;

/*
    User Agent: CSC207 Library App (taysen.victory@mail.utoronto.ca)
    Open Library: Book Search, Search Inside
    https://openlibrary.org/dev/docs/api/search

    https://openlibrary.org/search.json?q=the+lord+of+the+rings
 */
/** Controller that passes look up book requests from the view to the use case. */
public class LookUpBookController {
    private final LookUpBookInputBoundary interactor;

    /** Creates the controller for the look up book use case. */
    public LookUpBookController(LookUpBookInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Runs the look up book use case. */
    public void execute(String query) {
        LookUpBookInputData inputData = new LookUpBookInputData(query);
        interactor.execute(inputData);
    }

    /** Opens the book with the given id in the reader. */
    public void openBook(String bookId) {
        interactor.openBook(bookId);
    }
}
