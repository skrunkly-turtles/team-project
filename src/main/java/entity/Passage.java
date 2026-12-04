package entity;

/** A passage of a book that the user selected, together with its word count. */
public class Passage {
    Book book;
    String passage;
    int wordCount;

    /** Creates a new passage. */
    public Passage(Book book, String passage, int wordCount) {
        this.book = book;
        this.passage = passage;
        this.wordCount = wordCount;
    }

    public Book getBook() {
        return book;
    }

    public String getPassage() {
        return passage;
    }

    public String getText() {
        return passage;
    }

    public int getWordCount() {
        return wordCount;
    }
}
