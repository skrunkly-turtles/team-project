package use_case.search_in_book;

/**
 * What the user asked for: find this text inside the text of the book that is open.
 */
public record SearchInBookInputData(String bookText, String query) {
}
