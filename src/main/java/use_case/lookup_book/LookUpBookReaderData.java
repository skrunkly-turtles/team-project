package use_case.lookup_book;

/**
 * What the reader screen needs to show one opened book.
 */
public record LookUpBookReaderData(String bookId, String title, String text) {
    /** Creates a new look up book reader data. */
    public LookUpBookReaderData(String title, String text) {
        this("", title, text);
    }

    // Optional constructor: also says which book this is, so the reader can search inside it and
    // select passages.
}
