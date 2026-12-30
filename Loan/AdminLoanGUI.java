package Loan;

import Book.Book;
import Library.Library;
import Student.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class AdminLoanGUI extends JFrame implements ActionListener {
    private static final String STUDENTS_FILE = "students.txt";
    private static final String BOOKS_FILE = "books.txt";
    private static final String LOANS_FILE = "loans.txt";
    private static final double FINE_PER_DAY = 0.50;
    private static final int DEFAULT_LOAN_DAYS = 7;

    private final Library library = new Library();
    private boolean dataLoaded = false;

    private JComboBox<String> cmbRole;
    private JComboBox<String> cmbStudents;
    private JComboBox<String> cmbBooks;

    private JComboBox<String> cmbStudentClassFilter;
    private JTextField txtSearchStudent;
    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    private DefaultTableModel studentLoanHistoryModel;

    private JTextField txtLoanId;
    private JTextField txtBorrowDate;
    private JTextField txtDueDate;

    private JTextField txtSearchBook;
    private JTextField txtSelectedLoanId;
    private JTextField txtReturnDate;
    private JTextField txtPayAmount;

    private JTable bookTable;
    private DefaultTableModel bookTableModel;
    private DefaultTableModel loanTableModel;

    private JButton btnAddBook;
    private JButton btnEditBook;
    private JMenuItem menuAddBook;
    private JMenuItem menuEditBook;

    public AdminLoanGUI() {
        setTitle("Primary School Library Management System");
        setSize(1080, 660);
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
        dataLoaded = false;
        try {
            library.loadStudents(STUDENTS_FILE);
            library.loadBooks(BOOKS_FILE);
            library.loadLoans(LOANS_FILE);
            dataLoaded = true;
        } catch (IOException | RuntimeException e) {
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
        menuEditBook = new JMenuItem("Edit Book");
        JMenuItem borrowItem = new JMenuItem("Issue Loan");
        JMenuItem returnItem = new JMenuItem("Mark Returned");
        JMenuItem fineItem = new JMenuItem("Pay Fine");
        menuAddBook.addActionListener(e -> showAddBookDialog());
        menuEditBook.addActionListener(e -> showEditBookDialog());
        borrowItem.addActionListener(e -> handleIssueLoan());
        returnItem.addActionListener(e -> handleReturnBook());
        fineItem.addActionListener(e -> handlePayFine());
        actionMenu.add(menuAddBook);
        actionMenu.add(menuEditBook);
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

        cmbRole = new JComboBox<>(new String[]{"Librarian"});
        cmbRole.setEnabled(false);

        btnAddBook = new JButton("Add Book");
        btnAddBook.addActionListener(this);

        btnEditBook = new JButton("Edit Book");
        btnEditBook.addActionListener(this);

        JButton btnSave = new JButton("Save All");
        btnSave.addActionListener(this);

        bar.add(new JLabel("Role: "));
        bar.add(cmbRole);
        bar.addSeparator();
        bar.add(btnAddBook);
        bar.add(btnEditBook);
        bar.add(btnSave);

        add(bar, BorderLayout.NORTH);
    }

    // Event handler for the three toolbar buttons
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAddBook) {
            showAddBookDialog();
        } else if (e.getSource() == btnEditBook) {
            showEditBookDialog();
        } else {
            saveBooks();
        }
    }

    private void initTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Books & Search", buildBooksPanel());
        tabs.addTab("Loans & Fines", buildLoansPanel());
        tabs.addTab("Students", buildStudentsPanel());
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
        bookTable = new JTable(bookTableModel);
        bookTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && bookTable.getSelectedRow() >= 0) {
                    showEditBookDialog();
                }
            }
        });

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

    private JPanel buildStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Students by Class & Borrowed Books"));

        cmbStudentClassFilter = new JComboBox<>();
        cmbStudentClassFilter.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                refreshStudentTable();
            }
        });

        txtSearchStudent = new JTextField(22);
        txtSearchStudent.addActionListener(e -> refreshStudentTable());

        JButton btnSearch = new JButton("Filter");
        btnSearch.addActionListener(e -> refreshStudentTable());

        JButton btnReset = new JButton("Reset");
        btnReset.addActionListener(e -> {
            if (cmbStudentClassFilter.getItemCount() > 0) {
                cmbStudentClassFilter.setSelectedIndex(0);
            }
            txtSearchStudent.setText("");
            refreshStudentTable();
        });

        filterPanel.add(new JLabel("Class:"));
        filterPanel.add(cmbStudentClassFilter);
        filterPanel.add(new JLabel("Student Name / ID:"));
        filterPanel.add(txtSearchStudent);
        filterPanel.add(btnSearch);
        filterPanel.add(btnReset);

        studentTableModel = new DefaultTableModel(
                new String[]{
                        "Class", "Student ID", "Student Name",
                        "Active Borrowed Books", "Total Loans", "Unpaid Fine (RM)"
                }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = new JTable(studentTableModel);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshSelectedStudentLoans();
            }
        });

        studentLoanHistoryModel = new DefaultTableModel(
                new String[]{
                        "Loan ID", "Book", "Borrow Date", "Due Date",
                        "Return Date", "Status", "Fine (RM)", "Paid"
                }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable historyTable = new JTable(studentLoanHistoryModel);

        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Selected Student's Borrowed Books"));
        historyPanel.setPreferredSize(new Dimension(0, 210));
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        panel.add(historyPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void syncDueDateFromBorrowDate() {
        String raw = txtBorrowDate.getText().trim();
        if (raw.isEmpty()) return;
        try {
            LocalDate borrow = LocalDate.parse(raw);
            txtDueDate.setText(borrow.plusDays(DEFAULT_LOAN_DAYS).toString());
        } catch (DateTimeParseException ignored) {
        }
    }

    private boolean hasUnresolvedOverdue(String studentId) {
        for (Loan existing : library.getLoans()) {
            if (existing.getStudent() != null
                    && existing.getStudent().getStudentId().equalsIgnoreCase(studentId)) {
                boolean unpaid = !existing.isFinePaid() && existing.getFineAmount() > 0;
                boolean stillOverdue = existing.getReturnDate() == null
                        && "Overdue".equalsIgnoreCase(existing.getStatus());
                if (unpaid || stillOverdue) return true;
            }
        }
        return false;
    }

    private String formatPaidStatus(Loan l) {
        if (l.getFineAmount() > 0) {
            return l.isFinePaid() ? "Yes" : "No";
        }
        return l.isFinePaid() ? "Yes" : "-";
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

    private void showEditBookDialog() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String currentId = bookTableModel.getValueAt(selectedRow, 0).toString();
        Book book = library.findBook(currentId);
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Selected book not found.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField idField = new JTextField(book.getBookId());
        JTextField titleField = new JTextField(book.getTitle());
        JTextField totalField = new JTextField(String.valueOf(book.getTotalCopies()));
        JTextField availField = new JTextField(String.valueOf(book.getAvailableCopies()));

        Object[] fields = {
                "Book ID:", idField,
                "Title:", titleField,
                "Total Copies:", totalField,
                "Available Copies:", availField
        };

        int res = JOptionPane.showConfirmDialog(this, fields, "Edit Book", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                int total = Integer.parseInt(totalField.getText().trim());
                int avail = Integer.parseInt(availField.getText().trim());

                library.updateBook(book.getBookId(), idField.getText().trim(),
                        titleField.getText().trim(), total, avail);
                refreshAll();
                autoSave(false);
                JOptionPane.showMessageDialog(this, "Book updated successfully.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Copies must be valid numbers.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Edit Error", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Date format must be yyyy-MM-dd.",
                    "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (dueDate.isBefore(borrowDate)) {
            JOptionPane.showMessageDialog(this, "Due Date cannot be earlier than Borrow Date.",
                    "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (hasUnresolvedOverdue(studentId)) {
            JOptionPane.showMessageDialog(this,
                    "This student still has an overdue loan or unpaid fine.",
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
            JOptionPane.showMessageDialog(this, "Return Date format must be yyyy-MM-dd.",
                    "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Loan existing = library.findLoan(loanId);
        if (existing != null && existing.getBorrowDate() != null && !existing.getBorrowDate().isEmpty()) {
            try {
                LocalDate borrowDate = LocalDate.parse(existing.getBorrowDate());
                if (returnDate.isBefore(borrowDate)) {
                    JOptionPane.showMessageDialog(this, "Return Date cannot be earlier than Borrow Date.",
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
        if (!dataLoaded) {
            JOptionPane.showMessageDialog(this, "Not saved: files did not load correctly.");
            return;
        }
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

        refreshStudentClassFilter();
        txtLoanId.setText(library.getNextLoanId());
        refreshBookTable();
        refreshLoanTable();
        refreshStudentTable();
    }

    private void refreshStudentClassFilter() {
        if (cmbStudentClassFilter == null) return;
        String previous = (String) cmbStudentClassFilter.getSelectedItem();

        Set<String> classNames = new TreeSet<>();
        for (Student s : library.getStudents()) {
            if (s.getClassName() != null && !s.getClassName().trim().isEmpty()) {
                classNames.add(s.getClassName().trim());
            }
        }

        cmbStudentClassFilter.removeAllItems();
        cmbStudentClassFilter.addItem("All Classes");
        for (String cls : classNames) {
            cmbStudentClassFilter.addItem(cls);
        }

        if (previous != null) {
            cmbStudentClassFilter.setSelectedItem(previous);
        }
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
            if (l.getReturnDate() == null) {
                if (l.isOverdue(today) && !l.isFinePaid()) {
                    l.setStatus("Overdue");
                    l.setFineAmount(l.daysLate() * FINE_PER_DAY);
                }
            } else {
                if (l.daysLate() <= 0) {
                    l.setFineAmount(0.0);
                    l.setFinePaid(false);
                    l.setStatus("Returned");
                }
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
                    formatPaidStatus(l)
            });
        }
    }

    private void refreshStudentTable() {
        if (studentTableModel == null) return;
        String selectedStudentId = getSelectedStudentId();
        studentTableModel.setRowCount(0);

        String selectedClass = cmbStudentClassFilter == null || cmbStudentClassFilter.getSelectedItem() == null
                ? "All Classes"
                : cmbStudentClassFilter.getSelectedItem().toString();
        String query = txtSearchStudent == null ? "" : txtSearchStudent.getText().trim().toLowerCase();

        for (Student s : library.getStudents()) {
            String className = s.getClassName() != null ? s.getClassName().trim() : "-";
            boolean classMatch = "All Classes".equals(selectedClass) || className.equalsIgnoreCase(selectedClass);
            boolean queryMatch = query.isEmpty()
                    || s.getName().toLowerCase().contains(query)
                    || s.getStudentId().toLowerCase().contains(query);
            if (!classMatch || !queryMatch) continue;

            List<String> activeBooks = new ArrayList<>();
            int totalLoans = 0;
            double unpaidFine = 0.0;

            for (Loan l : library.getLoans()) {
                if (l.getStudent() != null && l.getStudent().getStudentId().equalsIgnoreCase(s.getStudentId())) {
                    totalLoans++;
                    if (l.getReturnDate() == null) {
                        String title = l.getBook() != null ? l.getBook().getTitle() : l.getLoanId();
                        activeBooks.add(title);
                    }
                    if (!l.isFinePaid() && l.getFineAmount() > 0) {
                        unpaidFine += l.getFineAmount();
                    }
                }
            }

            String borrowedSummary = activeBooks.isEmpty() ? "-" : String.join(", ", activeBooks);
            studentTableModel.addRow(new Object[]{
                    className,
                    s.getStudentId(),
                    s.getName(),
                    borrowedSummary,
                    totalLoans,
                    String.format("%.2f", unpaidFine)
            });
        }

        if (studentTableModel.getRowCount() > 0) {
            int rowToSelect = 0;
            if (selectedStudentId != null) {
                for (int i = 0; i < studentTableModel.getRowCount(); i++) {
                    if (selectedStudentId.equalsIgnoreCase(studentTableModel.getValueAt(i, 1).toString())) {
                        rowToSelect = i;
                        break;
                    }
                }
            }
            studentTable.setRowSelectionInterval(rowToSelect, rowToSelect);
        } else if (studentLoanHistoryModel != null) {
            studentLoanHistoryModel.setRowCount(0);
        }

        refreshSelectedStudentLoans();
    }

    private String getSelectedStudentId() {
        if (studentTable == null) return null;
        int row = studentTable.getSelectedRow();
        if (row < 0 || row >= studentTableModel.getRowCount()) return null;
        return studentTableModel.getValueAt(row, 1).toString();
    }

    private void refreshSelectedStudentLoans() {
        if (studentLoanHistoryModel == null) return;
        studentLoanHistoryModel.setRowCount(0);

        String studentId = getSelectedStudentId();
        if (studentId == null) return;

        for (Loan l : library.getLoans()) {
            if (l.getStudent() != null && l.getStudent().getStudentId().equalsIgnoreCase(studentId)) {
                String bookText = l.getBook() != null
                        ? l.getBook().getBookId() + " - " + l.getBook().getTitle()
                        : "-";
                studentLoanHistoryModel.addRow(new Object[]{
                        l.getLoanId(),
                        bookText,
                        l.getBorrowDate(),
                        l.getDueDate(),
                        l.getReturnDate() == null ? "-" : l.getReturnDate(),
                        l.getStatus(),
                        String.format("%.2f", l.getFineAmount()),
                        formatPaidStatus(l)
                });
            }
        }
    }
}