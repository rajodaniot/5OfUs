package Book;

public class Book {
    private String bookId;
    private String title;
    private int availableCopies;
    private int totalCopies;
    private boolean isAvailable;

    public Book(String bookId, String title, int totalCopies) {
        this.bookId = bookId;
        this.title = title;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.isAvailable = totalCopies > 0;

    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void decreaseAvailable() {
        if (availableCopies > 0) {
            availableCopies--;
            updateAvailablity();
        } else {
            System.out.println("Book is not available");
        }
    }

    private void updateAvailablity() {
        isAvailable = availableCopies > 0;

    }

    public void displayDetails() {
        System.out.println("Book ID: " + bookId);
        System.out.println("Title: " + title);
        System.out.println("Available Copies: " + availableCopies);
        System.out.println("Total Copies: " + totalCopies);
        System.out.println("Available: " + isAvailable);
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getTotalCopies() {
        return totalCopies;
    }
}
