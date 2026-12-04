package use_case.select_passage;

/** Output data produced by the select passage use case. */
public record SelectPassageOutputData(String passageText, int wordCount, String bookTitle,
    String bookAuthor, int start,
                                      int end) {
}
