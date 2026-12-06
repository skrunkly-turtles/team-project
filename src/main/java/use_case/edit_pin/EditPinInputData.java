package use_case.edit_pin;

/** Input data for the edit pin use case. */
public record EditPinInputData(int pinId, String description, String latitude, String longitude,
    String passageText,
                               String bookTitle, String author, String year) {
}