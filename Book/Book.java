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
        }
        updateAvailability();
    }

    public void increaseAvailable() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
        updateAvailability();
    }

    public void removeCopies(int qty) {
        if (qty <= 0) {
            System.out.println("Quantity must be more than 0.");
            return;
        }
        if (qty > availableCopies) {
            System.out.println("Cannot remove " + qty + " copies. Only "
                    + availableCopies + " copies are available.");
            return;
        }
        totalCopies -= qty;
        availableCopies -= qty;
        updateAvailability();
    }

    public void displayDetails() {
        System.out.println("Book ID          : " + bookId);
        System.out.println("Title            : " + title);
        System.out.println("Available Copies : " + availableCopies);
        System.out.println("Total Copies     : " + totalCopies);
        System.out.println("Status           : " + (isAvailable ? "Available" : "Not Available"));
    }

    private void updateAvailability() {
        isAvailable = availableCopies > 0;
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
