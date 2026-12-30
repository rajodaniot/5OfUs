package Book;

// Abstract class: common data for every item in the library
public abstract class LibraryItem implements Saveable {
    private String bookId;
    private String title;

    protected LibraryItem(String bookId, String title) {
        this.bookId = bookId;
        this.title = title;
    }

    // Abstract method: each subclass must say what type it is
    public abstract String getItemType();

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public String toString() {
        return getItemType() + ": " + bookId + " - " + title;
    }
}