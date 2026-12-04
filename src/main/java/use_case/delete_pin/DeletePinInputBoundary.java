package use_case.delete_pin;

/** Input boundary for the delete pin use case. */
public interface DeletePinInputBoundary {
    /** Runs the delete pin use case. */
    void execute(DeletePinInputData input);
}