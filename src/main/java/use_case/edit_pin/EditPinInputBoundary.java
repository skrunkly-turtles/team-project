package use_case.edit_pin;

/** Input boundary for the edit pin use case. */
public interface EditPinInputBoundary {

    /** Runs the edit pin use case. */
    void execute(EditPinInputData input);
}