package Loan;

import Book.Book;
import Library.Library;
import Student.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AdminLoanGUI extends JFrame {
    private static final String STUDENTS_FILE = "students.txt";
    private static final String BOOKS_FILE = "books.txt";
    private static final String LOANS_FILE = "loans.txt";
    private static final double FINE_PER_DAY = 0.50;
    private static final int DEFAULT_LOAN_DAYS = 7;

    private final Library library = new Library();

    private JComboBox<String> cmbRole;
    private JComboBox<String> cmbStudents;
    private JComboBox<String> cmbBooks;

    private JTextField txtLoanId;
    private JTextField txtBorrowDate;
    private JTextField txtDueDate;

    private JTextField txtSearchBook;
    private JTextField txtSelectedLoanId;
    private JTextField txtReturnDate;
    private JTextField txtPayAmount;

    private DefaultTableModel bookTableModel;
    private DefaultTableModel loanTableModel;

    private JButton btnAddBook;
    private JMenuItem menuAddBook;

    public AdminLoanGUI() {
        setTitle("Primary School Library Management System");
        setSize(1020, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        loadData();
        initMenuBar();
        initTopBar();
        initTabs();
        refreshAll();
    }

    private void loadData() {
        try {
            library.loadStudents(STUDENTS_FILE);
            library.loadBooks(BOOKS_FILE);
            library.loadLoans(LOANS_FILE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading files: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem reloadItem = new JMenuItem("Reload .txt");
        JMenuItem saveItem = new JMenuItem("Save All (.txt)");
        JMenuItem exitItem = new JMenuItem("Exit");
        reloadItem.addActionListener(e -> { loadData(); refreshAll(); });
        saveItem.addActionListener(e -> saveBooks());
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(reloadItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu actionMenu = new JMenu("Actions");
        menuAddBook = new JMenuItem("Add Book");
        JMenuItem borrowItem = new JMenuItem("Issue Loan");
        JMenuItem returnItem = new JMenuItem("Mark Returned");
        JMenuItem fineItem = new JMenuItem("Pay Fine");
        menuAddBook.addActionListener(e -> showAddBookDialog());
        borrowItem.addActionListener(e -> handleIssueLoan());
        returnItem.addActionListener(e -> handleReturnBook());
        fineItem.addActionListener(e -> handlePayFine());
        actionMenu.add(menuAddBook);
        actionMenu.add(borrowItem);
        actionMenu.add(returnItem);
        actionMenu.add(fineItem);

        menuBar.add(fileMenu);
        menuBar.add(actionMenu);
        setJMenuBar(menuBar);
    }

    private void initTopBar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);

        cmbRole = new JComboBox<>(new String[]{"Librarian", "Student"});
        cmbRole.addActionListener(e -> applyRolePermissions());

        btnAddBook = new JButton("Add Book");
        btnAddBook.addActionListener(e -> showAddBookDialog());

        JButton btnSave = new JButton("Save All");
        btnSave.addActionListener(e -> saveBooks());

        bar.add(new JLabel("Role: "));
        bar.add(cmbRole);
        bar.addSeparator();
        bar.add(btnAddBook);
        bar.add(btnSave);

        add(bar, BorderLayout.NORTH);
    }

    private void applyRolePermissions() {
        boolean isLibrarian = "Librarian".equals(cmbRole.getSelectedItem());
        btnAddBook.setEnabled(isLibrarian);
        menuAddBook.setEnabled(isLibrarian);
    }

    private void initTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Books & Search", buildBooksPanel());
        tabs.addTab("Loans & Fines", buildLoansPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearchBook = new JTextField(25);
        txtSearchBook.addActionListener(e -> refreshBookTable());
        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> refreshBookTable());
        top.add(new JLabel("Search (ID / Title):"));
        top.add(txtSearchBook);
        top.add(btnSearch);

        bookTableModel = new DefaultTableModel(
                new String[]{"Book ID", "Title", "Copies", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable bookTable = new JTable(bookTableModel);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildLoansPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel borrowPanel = new JPanel(new GridLayout(3, 4, 8, 6));
        borrowPanel.setBorder(BorderFactory.createTitledBorder("Issue Book Loan"));

        LocalDate today = LocalDate.now();
        txtLoanId = new JTextField("L001");
        txtLoanId.setEditable(false);
        cmbStudents = new JComboBox<>();
        cmbBooks = new JComboBox<>();
        txtBorrowDate = new JTextField(today.toString());
        txtDueDate = new JTextField(today.plusDays(DEFAULT_LOAN_DAYS).toString());

        txtBorrowDate.addActionListener(e -> syncDueDateFromBorrowDate());
        txtBorrowDate.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                syncDueDateFromBorrowDate();
            }
        });

        JButton btnBorrow = new JButton("Issue Loan");
        btnBorrow.addActionListener(e -> handleIssueLoan());

        borrowPanel.add(new JLabel("Loan ID:"));
        borrowPanel.add(txtLoanId);
        borrowPanel.add(new JLabel("Student:"));
        borrowPanel.add(cmbStudents);
        borrowPanel.add(new JLabel("Available Book:"));
        borrowPanel.add(cmbBooks);
        borrowPanel.add(new JLabel("Borrow Date:"));
        borrowPanel.add(txtBorrowDate);
        borrowPanel.add(new JLabel("Due Date:"));
        borrowPanel.add(txtDueDate);
        borrowPanel.add(new JLabel(""));
        borrowPanel.add(btnBorrow);

        loanTableModel = new DefaultTableModel(
                new String[]{"Loan ID", "Student", "Book", "Borrow Date", "Due Date", "Return Date", "Status", "Days Late", "Fine (RM)", "Paid"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable loanTable = new JTable(loanTableModel);
        loanTable.getSelectionModel().addListSelectionListener(e -> {
            int row = loanTable.getSelectedRow();
            if (row >= 0) {
                txtSelectedLoanId.setText(loanTableModel.getValueAt(row, 0).toString());
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bottom.setBorder(BorderFactory.createTitledBorder("Return Book & Fine Payment"));
        txtSelectedLoanId = new JTextField(7);
        txtReturnDate = new JTextField(today.toString(), 9);
        txtPayAmount = new JTextField("0.50", 7);

        JButton btnReturn = new JButton("Mark Returned");
        btnReturn.addActionListener(e -> handleReturnBook());
        JButton btnPay = new JButton("Record Fine Payment");
        btnPay.addActionListener(e -> handlePayFine());

        bottom.add(new JLabel("Loan ID:"));
        bottom.add(txtSelectedLoanId);
        bottom.add(new JLabel("Return Date:"));
        bottom.add(txtReturnDate);
        bottom.add(btnReturn);
        bottom.add(new JLabel("Amount (RM):"));
        bottom.add(txtPayAmount);
        bottom.add(btnPay);

        panel.add(borrowPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(loanTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void syncDueDateFromBorrowDate() {
        String raw = txtBorrowDate.getText().trim();
        if (raw.isEmpty()) return;
        try {
            LocalDate borrow = LocalDate.parse(raw);
            txtDueDate.setText(borrow.plusDays(DEFAULT_LOAN_DAYS).toString());
        } catch (DateTimeParseException ignored) {
            // Biar handleIssueLoan beri amaran format tarikh jika masih tidak sah
        }
    }

    private boolean hasUnresolvedOverdue(String studentId) {
        for (Loan existing : library.getLoans()) {
            if (existing.getStudent() != null
                    && existing.getStudent().getStudentId().equalsIgnoreCase(studentId)
                    && existing.getReturnDate() == null
                    && ("Overdue".equalsIgnoreCase(existing.getStatus())
                        || (!existing.isFinePaid() && existing.getFineAmount() > 0))) {
                return true;
            }
        }
        return false;
    }

    private void showAddBookDialog() {
        JTextField idField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField copiesField = new JTextField("1");
        Object[] fields = {"Book ID:", idField, "Title:", titleField, "Total Copies:", copiesField};

        int res = JOptionPane.showConfirmDialog(this, fields, "Add Book", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                int copies = Integer.parseInt(copiesField.getText().trim());
                library.addBook(new Book(idField.getText().trim(), titleField.getText().trim(), copies));
                refreshAll();
                autoSave(false);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleIssueLoan() {
        String sItem = (String) cmbStudents.getSelectedItem();
        String bItem = (String) cmbBooks.getSelectedItem();
        if (sItem == null || bItem == null) {
            JOptionPane.showMessageDialog(this, "Select a student and an available book.");
            return;
        }
        String studentId = sItem.split(" - ")[0].trim();
        String bookId = bItem.split(" - ")[0].trim();

        LocalDate borrowDate;
        LocalDate dueDate;
        try {
            borrowDate = LocalDate.parse(txtBorrowDate.getText().trim());
            dueDate = LocalDate.parse(txtDueDate.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tarikh mesti yyyy-MM-dd.",
                    "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (dueDate.isBefore(borrowDate)) {
            JOptionPane.showMessageDialog(this, "Due Date tidak boleh lebih awal daripada Borrow Date.",
                    "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (hasUnresolvedOverdue(studentId)) {
            JOptionPane.showMessageDialog(this,
                    "Pelajar ini masih ada pinjaman Overdue / denda belum selesai.",
                    "Borrow Blocked", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Loan loan = library.borrowBook(studentId, bookId, borrowDate.toString(), dueDate.toString());
            refreshAll();
            autoSave(false);
            JOptionPane.showMessageDialog(this, "Loan created: " + loan.getLoanId());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Borrow Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleReturnBook() {
        String loanId = txtSelectedLoanId.getText().trim();
        LocalDate returnDate;
        try {
            returnDate = LocalDate.parse(txtReturnDate.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format Return Date mesti yyyy-MM-dd.",
                    "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Loan existing = library.findLoan(loanId);
        if (existing != null && existing.getBorrowDate() != null && !existing.getBorrowDate().isEmpty()) {
            try {
                LocalDate borrowDate = LocalDate.parse(existing.getBorrowDate());
                if (returnDate.isBefore(borrowDate)) {
                    JOptionPane.showMessageDialog(this, "Return Date tidak boleh lebih awal daripada Borrow Date.",
                            "Date Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (DateTimeParseException ignored) {
            }
        }

        try {
            Loan loan = library.returnBook(loanId, returnDate.toString());
            refreshAll();
            autoSave(false);
            JOptionPane.showMessageDialog(this,
                    "Status: " + loan.getStatus() + "\nFine: RM " + String.format("%.2f", loan.getFineAmount()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Return Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handlePayFine() {
        try {
            double amount = Double.parseDouble(txtPayAmount.getText().trim());
            library.recordFinePayment(txtSelectedLoanId.getText().trim(), amount);
            refreshAll();
            autoSave(false);
            JOptionPane.showMessageDialog(this, "Payment recorded.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Payment Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void autoSave(boolean showSuccessDialog) {
        try {
            library.saveBooks(BOOKS_FILE);
            library.saveLoans(LOANS_FILE);
            if (showSuccessDialog) {
                JOptionPane.showMessageDialog(this, "Saved to " + BOOKS_FILE + " and " + LOANS_FILE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Save failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveBooks() {
        autoSave(true);
    }

    private void refreshAll() {
        cmbStudents.removeAllItems();
        for (Student s : library.getStudents()) {
            cmbStudents.addItem(s.getStudentId() + " - " + s.getName() + " (" + s.getClassName() + ")");
        }

        cmbBooks.removeAllItems();
        for (Book b : library.getBooks()) {
            if (b.isAvailable()) {
                cmbBooks.addItem(b.getBookId() + " - " + b.getTitle());
            }
        }

        txtLoanId.setText(String.format("L%03d", library.getLoans().size() + 1));
        refreshBookTable();
        refreshLoanTable();
    }

    private void refreshBookTable() {
        String q = txtSearchBook == null ? "" : txtSearchBook.getText().trim().toLowerCase();
        bookTableModel.setRowCount(0);
        for (Book b : library.getBooks()) {
            if (q.isEmpty() || b.getBookId().toLowerCase().contains(q) || b.getTitle().toLowerCase().contains(q)) {
                bookTableModel.addRow(new Object[]{
                        b.getBookId(), b.getTitle(),
                        b.getAvailableCopies() + "/" + b.getTotalCopies(),
                        b.getAvailabilityText()
                });
            }
        }
    }

    private void refreshLoanTable() {
        loanTableModel.setRowCount(0);
        String today = LocalDate.now().toString();
        for (Loan l : library.getLoans()) {
            if (l.getReturnDate() == null && l.isOverdue(today) && !l.isFinePaid()) {
                l.setStatus("Overdue");
                l.setFineAmount(l.daysLate() * FINE_PER_DAY);
            }
            String studentText = l.getStudent() != null
                    ? l.getStudent().getStudentId() + " - " + l.getStudent().getName()
                    : "-";
            String bookText = l.getBook() != null
                    ? l.getBook().getBookId() + " - " + l.getBook().getTitle()
                    : "-";
            loanTableModel.addRow(new Object[]{
                    l.getLoanId(),
                    studentText,
                    bookText,
                    l.getBorrowDate(), l.getDueDate(),
                    l.getReturnDate() == null ? "-" : l.getReturnDate(),
                    l.getStatus(), l.daysLate(),
                    String.format("%.2f", l.getFineAmount()),
                    l.isFinePaid() ? "Yes" : "No"
            });
        }
    }
}