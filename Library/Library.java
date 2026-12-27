
import Book.Book;
import Student.Student;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Library {
    private static final int G_MAX_SIZE = 100;
    private static final double finePerDay = 0.50;

    private Student[] students;
    private Book[] books;
    private Loan[] loans;

    private int studentCount;
    private int bookCount;
    private int loanCount;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Library() {
        students = new Student[G_MAX_SIZE];
        books = new Book[G_MAX_SIZE];
        loans = new Loan[G_MAX_SIZE];

        studentCount = 0;
        bookCount = 0;
        loanCount = 0;
    }

    public void loadStudents(String fileName) {
        studentCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;

            while ((line = reader.readLine()) != null && studentCount < G_MAX_SIZE) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|");

                if (parts.length >= 3) {
                    students[studentCount] = new Student(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim());

                    studentCount++;
                }
            }
        } catch (IOException e) {
            System.out.println("Unable to read " + fileName + ": " + e.getMessage());
        }
    }

    public void loadStudent(String fileName) {
        loadStudents(fileName);
    }

    public void loadBook(String fileName) {
        bookCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;

            while ((line = reader.readLine()) != null && bookCount < G_MAX_SIZE) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|");

                if (parts.length >= 2) {
                    boolean available = parts.length < 3
                            || Boolean.parseBoolean(parts[2].trim());

                    books[bookCount] = new Book(
                            parts[0].trim(),
                            parts[1].trim(),
                            available ? 1 : 0);

                    bookCount++;
                }
            }
        } catch (IOException e) {
            System.out.println("Unable to read " + fileName + ": " + e.getMessage());
        }
    }

    public void loadBooks(String fileName) {
        loadBook(fileName);
    }

    public Book searchBook(String keyword) {
        if (keyword == null) {
            return null;
        }

        String search = keyword.trim().toLowerCase();

        if (search.isEmpty()) {
            return null;
        }

        for (int i = 0; i < bookCount; i++) {
            if (books[i].getBookId().equalsIgnoreCase(search)
                    || books[i].getTitle().toLowerCase().contains(search)) {
                return books[i];
            }
        }

        return null;
    }

    public Loan borrowBook(String studentId, String bookId) {
        Student student = findStudent(studentId);
        Book book = findBook(bookId);

        if (student == null || book == null || !book.isAvailable()) {
            return null;
        }

        if (loanCount >= G_MAX_SIZE) {
            return null;
        }

        LocalDate borrowDate = LocalDate.now();

        String loanId = "L" + String.format("%03d", loanCount + 1);

        Loan loan = new Loan(
                loanId,
                student,
                book,
                borrowDate.format(FORMATTER),
                borrowDate.plusDays(7).format(FORMATTER));

        book.decreaseAvailable();
        loans[loanCount] = loan;
        loanCount++;

        return loan;
    }

    public void returnBook(String loanId) {
        Loan loan = findLoan(loanId);

        if (loan == null || loan.getReturnDate() != null) {
            return;
        }

        loan.markReturned(LocalDate.now().format(FORMATTER));
        loan.getBook().increaseAvailable();

        int daysLate = loan.daysLate();

        if (daysLate > 0) {
            loan.setFineAmount(daysLate * finePerDay);
        }
    }

    public double calculateFine(String loanId) {
        Loan loan = findLoan(loanId);

        if (loan == null) {
            return 0.0;
        }

        int daysLate = loan.daysLate();

        if (daysLate > 0) {
            loan.setFineAmount(daysLate * finePerDay);
        }

        return loan.getFineAmount();
    }

    public void recordFinePayment(String loanId, double amount) {
        Loan loan = findLoan(loanId);

        if (loan != null) {
            loan.payFine(amount);
        }
    }

    private Student findStudent(String studentId) {
        if (studentId == null) {
            return null;
        }

        for (int i = 0; i < studentCount; i++) {
            if (students[i].getStudentId().equalsIgnoreCase(studentId.trim())) {
                return students[i];
            }
        }

        return null;
    }

    private Book findBook(String bookId) {
        if (bookId == null) {
            return null;
        }

        for (int i = 0; i < bookCount; i++) {
            if (books[i].getBookId().equalsIgnoreCase(bookId.trim())) {
                return books[i];
            }
        }

        return null;
    }

    private Loan findLoan(String loanId) {
        if (loanId == null) {
            return null;
        }

        for (int i = 0; i < loanCount; i++) {
            if (loans[i].getLoanId().equalsIgnoreCase(loanId.trim())) {
                return loans[i];
            }
        }

        return null;
    }
}