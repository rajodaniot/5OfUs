package Loan;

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

    public void markReturned(String returnDate, double finePerDay) {
        this.returnDate = returnDate;

        if (returnDate == null || returnDate.isEmpty() || dueDate == null || dueDate.isEmpty()) {
            this.status = "Returned";
            this.fineAmount = 0.0;
            this.finePaid = false;
            return;
        }

        LocalDate due = LocalDate.parse(dueDate, FORMATTER);
        LocalDate ret = LocalDate.parse(returnDate, FORMATTER);

        if (ret.isAfter(due)) {
            long late = ChronoUnit.DAYS.between(due, ret);
            this.status = "Overdue";
            this.fineAmount = late * finePerDay;
            this.finePaid = false;
        } else {
            this.status = "Returned";
            this.fineAmount = 0.0;
            this.finePaid = false;
        }
    }

    // Method overloading
    public void markReturned(String returnDate) {
        markReturned(returnDate, 0.50);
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
        if (returnDate == null) {
            throw new IllegalStateException("Return the book before paying the fine.");
        }
        if (fineAmount <= 0) {
            throw new IllegalStateException("There is no unpaid fine.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than 0.");
        }
        if (amount > fineAmount) {
            throw new IllegalArgumentException("Amount is more than the fine.");
        }
        this.fineAmount -= amount;
        if (this.fineAmount <= 0) {
            this.fineAmount = 0.0;
            this.finePaid = true;
            if ("Overdue".equals(this.status)) {
                this.status = "Returned";
            }
        }
    }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public String getBorrowDate() { return borrowDate; }
    public void setBorrowDate(String borrowDate) { this.borrowDate = borrowDate; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getFineAmount() { return fineAmount; }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = Math.max(0.0, fineAmount);
    }

    public boolean isFinePaid() { return finePaid; }
    public void setFinePaid(boolean finePaid) { this.finePaid = finePaid; }
}