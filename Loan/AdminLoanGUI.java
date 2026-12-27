import Book.Book;
// import Loan.Loan;
import Student.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdminLoanGUI extends JFrame {
    private static final String STUDENTS_FILE = "students.txt";
    private static final String BOOKS_FILE = "books.txt";
    private static final double FINE_PER_DAY = 0.50;

    private final List<Student> students = new ArrayList<>();
    private final List<Book> books = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();

    private JComboBox<StudentItem> cmbStudents;
    private JComboBox<BookItem> cmbBooks;
    private JTextField txtLoanId;
    private JTextField txtBorrowDate;
    private JTextField txtDueDate;

    private JTextField txtSelectedLoanId;
    private JTextField txtReturnDate;
    private JTextField txtPayAmount;

    private DefaultTableModel tableModel;
    private JTable loanTable;

    public AdminLoanGUI() {
        setTitle("Library Admin - Loan Management");
        setSize(960, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        loadStudentsFromTxt(STUDENTS_FILE);
        loadBooksFromTxt(BOOKS_FILE);

        add(buildAdminBorrowPanel(), BorderLayout.NORTH);
        add(buildLoansTablePanel(), BorderLayout.CENTER);
        add(buildReturnAndFinePanel(), BorderLayout.SOUTH);

        refreshBookDropdown();
        refreshLoansTable();
    }

    private JPanel buildAdminBorrowPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Admin: Issue Book Loan"));

        txtLoanId = new JTextField("L001");
        cmbStudents = new JComboBox<>();
        for (Student s : students) {
            cmbStudents.addItem(new StudentItem(s));
        }

        cmbBooks = new JComboBox<>();
        txtBorrowDate = new JTextField(LocalDate.now().toString());
        txtDueDate = new JTextField(LocalDate.now().plusDays(7).toString());

        JButton btnBorrow = new JButton("Issue Loan");
        btnBorrow.addActionListener(e -> handleIssueLoan());

        JButton btnReloadTxt = new JButton("Reload .txt Lists");
        btnReloadTxt.addActionListener(e -> {
            students.clear();
            books.clear();
            loadStudentsFromTxt(STUDENTS_FILE);
            loadBooksFromTxt(BOOKS_FILE);
            cmbStudents.removeAllItems();
            for (Student s : students) {
                cmbStudents.addItem(new StudentItem(s));
            }
            refreshBookDropdown();
            JOptionPane.showMessageDialog(this, "Senarai student & book dimuat semula daripada fail .txt.");
        });

        panel.add(new JLabel("Loan ID:"));
        panel.add(txtLoanId);
        panel.add(new JLabel("Select Student:"));
        panel.add(cmbStudents);

        panel.add(new JLabel("Select Available Book:"));
        panel.add(cmbBooks);
        panel.add(new JLabel("Borrow Date (yyyy-MM-dd):"));
        panel.add(txtBorrowDate);

        panel.add(new JLabel("Due Date (yyyy-MM-dd):"));
        panel.add(txtDueDate);
        panel.add(btnReloadTxt);
        panel.add(btnBorrow);

        return panel;
    }

    private JPanel buildLoansTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Active / Overdue / Returned Loans"));

        String[] cols = {
                "Loan ID", "Student", "Book", "Borrow Date",
                "Due Date", "Return Date", "Status", "Days Late",
                "Fine (RM)", "Paid"
        };

        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        loanTable = new JTable(tableModel);
        loanTable.getSelectionModel().addListSelectionListener(e -> {
            int row = loanTable.getSelectedRow();
            if (row >= 0) {
                txtSelectedLoanId.setText(tableModel.getValueAt(row, 0).toString());
            }
        });

        panel.add(new JScrollPane(loanTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReturnAndFinePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Admin: Return Book & Fine Payment"));

        txtSelectedLoanId = new JTextField(7);
        txtReturnDate = new JTextField(LocalDate.now().toString(), 9);
        txtPayAmount = new JTextField("0.00", 7);

        JButton btnReturn = new JButton("Mark Returned");
        btnReturn.addActionListener(e -> handleReturnBook());

        JButton btnPayFine = new JButton("Record Fine Payment");
        btnPayFine.addActionListener(e -> handlePayFine());

        panel.add(new JLabel("Loan ID:"));
        panel.add(txtSelectedLoanId);
        panel.add(new JLabel("Return Date:"));
        panel.add(txtReturnDate);
        panel.add(btnReturn);
        panel.add(new JLabel("Fine Amount (RM):"));
        panel.add(txtPayAmount);
        panel.add(btnPayFine);

        return panel;
    }

    private void handleIssueLoan() {
        StudentItem selectedStudentItem = (StudentItem) cmbStudents.getSelectedItem();
        BookItem selectedBookItem = (BookItem) cmbBooks.getSelectedItem();

        if (selectedStudentItem == null || selectedBookItem == null) {
            JOptionPane.showMessageDialog(this, "Pastikan ada student dan buku yang tersedia dipilih.");
            return;
        }

        String loanId = txtLoanId.getText().trim();
        String borrowDate = txtBorrowDate.getText().trim();
        String dueDate = txtDueDate.getText().trim();

        if (loanId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sila masukkan Loan ID.");
            return;
        }

        Book book = selectedBookItem.book;
        book.decreaseAvailable();

        Loan loan = new Loan(loanId, selectedStudentItem.student, book, borrowDate, dueDate);
        loans.add(loan);

        refreshBookDropdown();
        refreshLoansTable();
        txtLoanId.setText("L00" + (loans.size() + 1));
    }

    private void handleReturnBook() {
        Loan loan = findLoanById(txtSelectedLoanId.getText().trim());
        if (loan == null) {
            JOptionPane.showMessageDialog(this, "Loan ID tidak dijumpai.");
            return;
        }

        String returnDate = txtReturnDate.getText().trim();
        loan.markReturned(returnDate);

        if (loan.getBook() != null) {
            loan.getBook().increaseAvailable();
        }

        int late = loan.daysLate();
        if (late > 0 && !loan.isFinePaid()) {
            loan.setFineAmount(late * FINE_PER_DAY);
        }

        refreshBookDropdown();
        refreshLoansTable();
    }

    private void handlePayFine() {
        Loan loan = findLoanById(txtSelectedLoanId.getText().trim());
        if (loan == null) {
            JOptionPane.showMessageDialog(this, "Loan ID tidak dijumpai.");
            return;
        }

        try {
            double amount = Double.parseDouble(txtPayAmount.getText().trim());
            loan.payFine(amount);
            refreshLoansTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah bayaran tidak sah.");
        }
    }

    private void refreshBookDropdown() {
        cmbBooks.removeAllItems();
        for (Book b : books) {
            if (b.isAvailable()) {
                cmbBooks.addItem(new BookItem(b));
            }
        }
    }

    private void refreshLoansTable() {
        tableModel.setRowCount(0);
        String today = LocalDate.now().toString();

        for (Loan l : loans) {
            if (l.getReturnDate() == null && l.isOverdue(today) && !l.isFinePaid()) {
                l.setStatus("Overdue");
                l.setFineAmount(l.daysLate() * FINE_PER_DAY);
            }

            String sText = l.getStudent() != null
                    ? l.getStudent().getStudentId() + " - " + l.getStudent().getName()
                    : "-";
            String bText = l.getBook() != null
                    ? l.getBook().getBookId() + " - " + l.getBook().getTitle()
                    : "-";

            tableModel.addRow(new Object[] {
                    l.getLoanId(),
                    sText,
                    bText,
                    l.getBorrowDate(),
                    l.getDueDate(),
                    l.getReturnDate() == null ? "-" : l.getReturnDate(),
                    l.getStatus(),
                    l.daysLate(),
                    String.format("%.2f", l.getFineAmount()),
                    l.isFinePaid() ? "Yes" : "No"
            });
        }
    }

    private Loan findLoanById(String id) {
        for (Loan l : loans) {
            if (l.getLoanId().equalsIgnoreCase(id)) {
                return l;
            }
        }
        return null;
    }

    private void loadStudentsFromTxt(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            students.add(makeStudent("S001", "Aisyah", "1 Cemerlang"));
            students.add(makeStudent("S002", "Danish", "1 Bestari"));
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#"))
                    continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    students.add(makeStudent(parts[0].trim(), parts[1].trim(), parts[2].trim()));
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal baca " + fileName + ": " + e.getMessage());
        }
    }

    private void loadBooksFromTxt(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            books.add(makeBook("B001", "Pengembaraan Hutan", true));
            books.add(makeBook("B002", "Sains Tahun 1", true));
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#"))
                    continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    boolean avail = parts.length >= 3 ? Boolean.parseBoolean(parts[2].trim()) : true;
                    books.add(makeBook(parts[0].trim(), parts[1].trim(), avail));
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal baca " + fileName + ": " + e.getMessage());
        }
    }

    private Student makeStudent(String id, String name, String className) {
        return new Student(id, name, className) {
            @Override
            public String getDetails() {
                return getStudentId() + " | " + getName() + " | " + getClassName();
            }
        };
    }

    private Book makeBook(String id, String title, boolean available) {
        return new Book(id, title, available ? 1 : 0) { //accepts three parameters, last saya tukar boolean bcs dia tak ada
            private boolean avail = available;

            @Override
            public boolean isAvailable() {
                return avail;
            }

            @Override
            public void decreaseAvailable() {
                avail = false;
            }

            @Override
            public void increaseAvailable() {
                avail = true;
            }

            @Override
            public void removeCopies(int qty) {
            }

            @Override
            public void displayDetails() {
            }
        };
    }

    private static class StudentItem {
        final Student student;

        StudentItem(Student student) {
            this.student = student;
        }

        @Override
        public String toString() {
            return student.getStudentId() + " - " + student.getName() + " (" + student.getClassName() + ")";
        }
    }

    private static class BookItem {
        final Book book;

        BookItem(Book book) {
            this.book = book;
        }

        @Override
        public String toString() {
            return book.getBookId() + " - " + book.getTitle();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminLoanGUI().setVisible(true));
    }
}
