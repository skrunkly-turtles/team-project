package use_case.select_passage;

/**
 * What the user asked for: keep the part of the open book between these two positions.
 *
 * @param start position of the first selected character
 * @param end   position just after the last selected character
 */
public record SelectPassageInputData(String bookId, int start, int end) {
}
