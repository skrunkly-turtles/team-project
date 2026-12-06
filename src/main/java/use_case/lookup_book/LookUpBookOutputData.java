package use_case.lookup_book;

import java.util.ArrayList;
import java.util.List;

/** Output data produced by the look up book use case. */
public class LookUpBookOutputData {
    private final List<String> books;
    private List<String> bookIds = new ArrayList<>();

    /** Creates the output data for the look up book use case. */
    public LookUpBookOutputData(List<String> booksAsString) {
        this.books = booksAsString;
    }

    // Optional constructor: also carries each book's id so a chosen book can be opened later.
    /** Creates the output data for the look up book use case. */
    public LookUpBookOutputData(List<String> booksAsString, List<String> bookIds) {
        this.books = booksAsString;
        this.bookIds = bookIds;
    }

    public List<String> getBooks() {
        return books;
    }

    public List<String> getBookIds() {
        return bookIds;
    }
}
