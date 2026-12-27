import Book.Book;
import Student.Student;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Loan {
    private String loanId;
    private Student student;
    private Book book;
    private String borrowDate;
    private String dueDate;
    private String returnDate;
    private String status;
    private double fineAmount;
    private boolean finePaid;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Loan(String loanId, Student student, Book book, String borrowDate, String dueDate) {
        this.loanId = loanId;
        this.student = student;
        this.book = book;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.status = "Active";
        this.fineAmount = 0.0;
        this.finePaid = false;
    }

    public void markReturned(String returnDate) {
        this.returnDate = returnDate;
        if (isOverdue(returnDate)) {
            this.status = "Overdue";
        } else {
            this.status = "Returned";
        }
    }

    public boolean isOverdue(String currentDate) {
        if (dueDate == null || currentDate == null || dueDate.isEmpty() || currentDate.isEmpty()) {
            return false;
        }
        LocalDate due = LocalDate.parse(dueDate, FORMATTER);
        LocalDate current = LocalDate.parse(currentDate, FORMATTER);
        return current.isAfter(due);
    }

    public int daysLate() {
        if (dueDate == null || dueDate.isEmpty()) {
            return 0;
        }
        String refDateStr = (returnDate != null && !returnDate.isEmpty())
                ? returnDate
                : LocalDate.now().format(FORMATTER);

        LocalDate due = LocalDate.parse(dueDate, FORMATTER);
        LocalDate ref = LocalDate.parse(refDateStr, FORMATTER);

        long diff = ChronoUnit.DAYS.between(due, ref);
        return diff > 0 ? (int) diff : 0;
    }

    public void payFine(double amount) {
        if (amount <= 0) {
            return;
        }
        this.fineAmount -= amount;
        if (this.fineAmount <= 0) {
            this.fineAmount = 0.0;
            this.finePaid = true;
        }
    }

    // Getters & Setters
    public String getLoanId() {
        return loanId;
    }

    public void setLoanId(String loanId) {
        this.loanId = loanId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(String borrowDate) {
        this.borrowDate = borrowDate;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = Math.max(0.0, fineAmount);
        this.finePaid = (this.fineAmount == 0.0);
    }

    public boolean isFinePaid() {
        return finePaid;
    }

    public void setFinePaid(boolean finePaid) {
        this.finePaid = finePaid;
    }
}