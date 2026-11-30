package use_case.select_passage;

public class SelectPassageOutputData {
    private final String passageText;
    private final int wordCount;
    private final String bookTitle;
    private final String bookAuthor;
    private final int start;
    private final int end;

    public SelectPassageOutputData(String passageText, int wordCount, String bookTitle, String bookAuthor,
                                   int start, int end) {
        this.passageText = passageText;
        this.wordCount = wordCount;
        this.bookTitle = bookTitle;
        this.bookAuthor = bookAuthor;
        this.start = start;
        this.end = end;
    }

    public String getPassageText() { return passageText; }
    public int getWordCount() { return wordCount; }
    public String getBookTitle() { return bookTitle; }
    public String getBookAuthor() { return bookAuthor; }
    public int getStart() { return start; }
    public int getEnd() { return end; }
}
