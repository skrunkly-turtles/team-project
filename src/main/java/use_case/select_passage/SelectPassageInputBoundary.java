package use_case.select_passage;

/** Input boundary for the select passage use case. */
public interface SelectPassageInputBoundary {
    /** Runs the select passage use case. */
    void execute(SelectPassageInputData inputData);
}
