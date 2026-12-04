package use_case.select_passage;

import java.util.List;
import models.Book;
import models.Passage;

/** Data access operations needed by the select passage use case. */
public interface SelectPassageDataAccessInterface {
    /** Returns the book with the given id. */
    Book getById(String bookId);

    /** Stores the selected passage. */
    void savePassage(Passage passage);

    /** Returns all stored passages. */
    List<Passage> getPassages();
}
