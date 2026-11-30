package use_case.lookup;

public interface SearchInBookOutputBoundary {
    void prepareSuccessView(SearchInBookOutputData outputData);

    void prepareFailView(String error);
}
