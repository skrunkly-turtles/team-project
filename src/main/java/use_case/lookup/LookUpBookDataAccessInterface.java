package use_case.lookup;

import java.util.List;
import models.Book;

/** Data access operations needed by the look up book use case. */
public interface LookUpBookDataAccessInterface {
    /** Searches for books whose title matches the given text. */
    List<Book> searchByTitle(String title);

    /** Returns the book with the given id, including its text. */
    Book getById(String bookId);
}
