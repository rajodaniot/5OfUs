package Library;

import Book.Book;
import Loan.Loan;
import Student.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class Library {
    private static final double FINE_PER_DAY = 0.50;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final List<Student> students = new ArrayList<>();
    private final List<Book> books = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();

    public void loadStudents(String fileName) throws IOException {
        students.clear();
        File file = new File(fileName);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    students.add(new Student(parts[0].trim(), parts[1].trim(), parts[2].trim()));
                }
            }
        }
    }

    public void loadBooks(String fileName) throws IOException {
        books.clear();
        File file = new File(fileName);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    String id = parts[0].trim();
                    String title = parts[1].trim();
                    try {
                        int available = Integer.parseInt(parts[2].trim());
                        int total = Integer.parseInt(parts[3].trim());
                        books.add(new Book(id, title, available, total));
                    } catch (NumberFormatException e) {
                        throw new IOException("Invalid number in book record: " + line, e);
                    }
                } else if (parts.length >= 2) {
                    boolean available = parts.length < 3 || Boolean.parseBoolean(parts[2].trim());
                    Book book = new Book(parts[0].trim(), parts[1].trim(), 1);
                    book.setAvailable(available);
                    books.add(book);
                }
            }
        }
    }

    public void saveBooks(String fileName) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Book b : books) {
                writer.write(b.toFileString());
                writer.newLine();
            }
        }
    }

    public void saveLoans(String fileName) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Loan l : loans) {
                String studentId = l.getStudent() != null ? l.getStudent().getStudentId() : "";
                String bookId = l.getBook() != null ? l.getBook().getBookId() : "";
                String returnDate = l.getReturnDate() == null ? "null" : l.getReturnDate();

                String line = String.join("|",
                        l.getLoanId(),
                        studentId,
                        bookId,
                        l.getBorrowDate(),
                        l.getDueDate(),
                        returnDate,
                        l.getStatus(),
                        String.valueOf(l.getFineAmount()),
                        String.valueOf(l.isFinePaid())
                );
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public void loadLoans(String fileName) throws IOException {
        loans.clear();
        File file = new File(fileName);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] p = line.split("\\|");
                if (p.length < 9) continue;

                String loanId = p[0].trim();
                Student student = findStudent(p[1].trim());
                Book book = findBook(p[2].trim());
                String borrowDate = p[3].trim();
                String dueDate = p[4].trim();
                String returnDate = "null".equalsIgnoreCase(p[5].trim()) ? null : p[5].trim();
                String status = p[6].trim();
                double fineAmount;
                try {
                    fineAmount = Double.parseDouble(p[7].trim());
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid fine in loan record: " + line, e);
                }
                boolean finePaid = Boolean.parseBoolean(p[8].trim());

                Loan loan = new Loan(loanId, student, book, borrowDate, dueDate);
                loan.setReturnDate(returnDate);
                loan.setStatus(status);
                loan.setFineAmount(fineAmount);
                loan.setFinePaid(finePaid);

                loans.add(loan);
            }
        }
    }

    // '|' separates the fields in the file, so it cannot be part of the data
    private void validateText(String id, String title) {
        if (id == null || id.trim().isEmpty() || title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Book ID and title are required.");
        }
        if (id.contains("|") || title.contains("|")) {
            throw new IllegalArgumentException("Book ID and title cannot contain '|'.");
        }
    }

    private LocalDate parseDate(String date) {
        if (date == null) throw new IllegalArgumentException("Date is required.");
        try {
            return LocalDate.parse(date, FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date must be yyyy-MM-dd: " + date);
        }
    }

    public void addBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Book is required.");
        validateText(book.getBookId(), book.getTitle());
        if (findBook(book.getBookId()) != null) {
            throw new IllegalArgumentException("Duplicate Book ID: " + book.getBookId());
        }
        books.add(book);
    }

    public void updateBook(String oldBookId, String newBookId, String newTitle, int totalCopies, int availableCopies) {
        Book book = findBook(oldBookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found: " + oldBookId);
        }
        validateText(newBookId, newTitle);

        String cleanNewId = newBookId.trim();
        Book existingWithNewId = findBook(cleanNewId);
        if (existingWithNewId != null && existingWithNewId != book) {
            throw new IllegalArgumentException("Duplicate Book ID: " + cleanNewId);
        }
        if (totalCopies < 0 || availableCopies < 0 || availableCopies > totalCopies) {
            throw new IllegalArgumentException("Invalid copies count (0 <= available <= total).");
        }

        book.setBookId(cleanNewId);
        book.setTitle(newTitle.trim());
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
    }

    public Book searchBook(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return null;
        String q = keyword.trim().toLowerCase();
        for (Book b : books) {
            if (b.getBookId().toLowerCase().equals(q) || b.getTitle().toLowerCase().contains(q)) {
                return b;
            }
        }
        return null;
    }

    public Loan borrowBook(String studentId, String bookId, String borrowDateStr, String dueDateStr) {
        Student student = findStudent(studentId);
        if (student == null) throw new IllegalArgumentException("Student not found: " + studentId);

        Book book = findBook(bookId);
        if (book == null) throw new IllegalArgumentException("Book not found: " + bookId);
        if (!book.isAvailable()) throw new IllegalStateException("Book is Not Available.");
        if (parseDate(dueDateStr).isBefore(parseDate(borrowDateStr))) {
            throw new IllegalArgumentException("Due date cannot be before borrow date.");
        }

        String loanId = getNextLoanId();
        Loan loan = new Loan(loanId, student, book, borrowDateStr, dueDateStr);
        book.decreaseAvailable();
        loans.add(loan);
        return loan;
    }

    public String getNextLoanId() {
        int max = 0;
        for (Loan l : loans) {
            String id = l.getLoanId();
            if (id != null && id.startsWith("L")) {
                try {
                    int num = Integer.parseInt(id.substring(1).trim());
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("L%03d", max + 1);
    }

    public Loan returnBook(String loanId, String returnDateStr) {
        Loan loan = findLoan(loanId);
        if (loan == null) throw new IllegalArgumentException("Loan ID not found: " + loanId);
        if (loan.getReturnDate() != null) throw new IllegalStateException("Loan already returned.");
        parseDate(returnDateStr);

        loan.markReturned(returnDateStr, FINE_PER_DAY);
        if (loan.getBook() != null) {
            loan.getBook().increaseAvailable();
        }

        int late = loan.daysLate();
        if (late > 0) {
            loan.setFineAmount(late * FINE_PER_DAY);
            loan.setFinePaid(false);
            loan.setStatus("Overdue");
        } else {
            loan.setFineAmount(0.0);
            loan.setFinePaid(true);
            loan.setStatus("Returned");
        }
        return loan;
    }

    public double calculateFine(String loanId) {
        Loan loan = findLoan(loanId);
        if (loan == null) throw new IllegalArgumentException("Loan ID not found: " + loanId);
        int late = loan.daysLate();
        if (late > 0 && !loan.isFinePaid()) {
            loan.setFineAmount(late * FINE_PER_DAY);
        }
        return loan.getFineAmount();
    }

    public void recordFinePayment(String loanId, double amount) {
        Loan loan = findLoan(loanId);
        if (loan == null) throw new IllegalArgumentException("Loan ID not found: " + loanId);
        loan.payFine(amount);
    }

    public Student findStudent(String studentId) {
        if (studentId == null) return null;
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(studentId.trim())) return s;
        }
        return null;
    }

    public Book findBook(String bookId) {
        if (bookId == null) return null;
        for (Book b : books) {
            if (b.getBookId().equalsIgnoreCase(bookId.trim())) return b;
        }
        return null;
    }

    public Loan findLoan(String loanId) {
        if (loanId == null) return null;
        for (Loan l : loans) {
            if (l.getLoanId().equalsIgnoreCase(loanId.trim())) return l;
        }
        return null;
    }

    public List<Student> getStudents() { return students; }
    public List<Book> getBooks() { return books; }
    public List<Loan> getLoans() { return loans; }
    public static String todayStr() { return LocalDate.now().format(FORMATTER); }
}