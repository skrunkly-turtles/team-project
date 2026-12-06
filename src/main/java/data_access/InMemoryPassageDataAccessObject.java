package data_access;

import entity.Book;
import entity.Passage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import use_case.lookup_book.LookUpBookDataAccessInterface;
import use_case.select_passage.SelectPassageDataAccessInterface;

/**
 * Keeps selected passages in memory (they are gone when the app closes).
 * Books are looked up through the book data access we already have, so only one place knows about
 * the library.
 */
public class InMemoryPassageDataAccessObject implements SelectPassageDataAccessInterface {
    private final LookUpBookDataAccessInterface books;
    // safe: the view saves from a background thread
    private final List<Passage> passages = new CopyOnWriteArrayList<>();

    /** Creates a new in-memory passage data access object. */
    public InMemoryPassageDataAccessObject(LookUpBookDataAccessInterface books) {
        this.books = books;
    }

    @Override
    public Book getById(String bookId) {
        return books.getById(bookId);
    }

    @Override
    public void savePassage(Passage passage) {
        passages.add(passage);
    }

    @Override
    public List<Passage> getPassages() {
        return new ArrayList<>(passages);
    }
}
