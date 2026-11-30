package use_case.lookup;

public interface SelectPassageOutputBoundary {
    void prepareSuccessView(SelectPassageOutputData outputData);

    void prepareFailView(String error);
}
