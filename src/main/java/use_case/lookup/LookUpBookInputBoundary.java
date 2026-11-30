package use_case.lookup;

public interface LookUpBookInputBoundary {
    void execute(LookUpBookInputData lookUpBookInputData);

    void openBook(String bookId);
}
