package use_case.lookup;

/**
 * What the user asked for: find this text inside the text of the book that is open.
 */
public record SearchInBookInputData(String bookText, String query) {
}
