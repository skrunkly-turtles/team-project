package use_case.select_passage;

public interface SelectPassageOutputBoundary {
    void prepareSuccessView(SelectPassageOutputData outputData);

    void prepareFailView(String error);
}
