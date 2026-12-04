package use_case.pin_details;

/**
 * Immutable book metadata and passage text received by the unsaved creation flow.
 */
public record SelectedPassage(String bookTitle, String author, String text) {
    /**
     * Captures the library result without retaining a mutable Book or Pin entity.
     *
     * @param bookTitle title of the source book
     * @param author    source author, or null when unavailable
     * @param text      selected nonblank passage
     */
    public SelectedPassage(String bookTitle, String author, String text) {
        if (bookTitle == null || bookTitle.isBlank() || text == null || text.isBlank()) {
            throw new IllegalArgumentException("A book title and passage are required.");
        }
        this.bookTitle = bookTitle.trim();
        this.author = author == null ? "" : author.trim();
        this.text = text.trim();
    }

        /**
     * Returns the source book title.
     *
     * @return source book title
     */
    @Override
    public String bookTitle() {
        return bookTitle;
    }

        /**
     * Returns the source author, empty when unavailable.
     *
     * @return source author, empty when unavailable
     */
    @Override
    public String author() {
        return author;
    }

        /**
     * Returns the selected passage text.
     *
     * @return selected passage text
     */
    @Override
    public String text() {
        return text;
    }
}
