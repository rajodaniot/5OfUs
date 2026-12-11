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
            isAvailable = availableCopies > 0;
        } else {
            System.out.println("Book is not available");
        }
    }

    public void increaseAvailable() {
        if (availableCopies < totalCopies) {
            availableCopies++;
            isAvailable = availableCopies > 0;
        }
    }

    public void removeCopies(int qty) {
        if (qty > 0 && qty <= availableCopies) {
            availableCopies -= qty;
            totalCopies -= qty;
            isAvailable = availableCopies > 0;
        } else {
            System.out.println("Invalid quantity or insufficient available copies. ");
        }
    }

    public void displayDetails() {
        System.out.println("Book ID: " + bookId);
        System.out.println("Title: " + title);
        System.out.println("Available Copies: " + availableCopies);
        System.out.println("Total Copies: " + totalCopies);
        System.out.println("Available: " + isAvailable);
    }
}
