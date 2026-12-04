package use_case.select_passage;

import entity.Book;
import entity.Passage;
import java.util.List;

/** Data access operations needed by the select passage use case. */
public interface SelectPassageDataAccessInterface {
    /** Returns the book with the given id. */
    Book getById(String bookId);

    /** Stores the selected passage. */
    void savePassage(Passage passage);

    /** Returns all stored passages. */
    List<Passage> getPassages();
}
