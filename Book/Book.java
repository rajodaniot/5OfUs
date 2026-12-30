package Book;

public class Book extends LibraryItem {          // Inheritance
    private int availableCopies;
    private int totalCopies;
    private boolean isAvailable;

    public Book(String bookId, String title, int totalCopies) {
        this(bookId, title, totalCopies, totalCopies);   // Constructor overloading
    }

    public Book(String bookId, String title, int availableCopies, int totalCopies) {
        super(bookId, title);
        this.totalCopies = Math.max(0, totalCopies);
        this.availableCopies = Math.max(0, Math.min(availableCopies, this.totalCopies));
        updateAvailability();
    }

    @Override                                     // Polymorphism (overriding)
    public String getItemType() { return "Book"; }

    @Override
    public String toFileString() {
        return getBookId() + "|" + getTitle() + "|" + availableCopies + "|" + totalCopies;
    }

    public boolean isAvailable() { return isAvailable; }

    public String getAvailabilityText() {
        return isAvailable ? "Available" : "Not Available";
    }

    public void setAvailable(boolean available) {
        if (available && availableCopies == 0 && totalCopies > 0) {
            availableCopies = totalCopies;
        } else if (!available) {
            availableCopies = 0;
        }
        updateAvailability();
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

    public boolean removeCopies(int qty) {
        if (qty <= 0 || qty > availableCopies) {
            return false;
        }
        totalCopies -= qty;
        availableCopies -= qty;
        updateAvailability();
        return true;
    }

    private void updateAvailability() {
        isAvailable = availableCopies > 0;
    }

    public int getAvailableCopies() { return availableCopies; }
    public int getTotalCopies() { return totalCopies; }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = Math.max(0, totalCopies);
        if (this.availableCopies > this.totalCopies) {
            this.availableCopies = this.totalCopies;
        }
        updateAvailability();
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = Math.max(0, Math.min(availableCopies, this.totalCopies));
        updateAvailability();
    }
}