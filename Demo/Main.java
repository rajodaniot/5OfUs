// package Demo;

import Book.Book;
// import Library.Library;
// import Loan.Loan;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Library library = new Library();
        library.loadStudents("students.txt");
        library.loadBook("books.txt");

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            printMenu();
            choice = readInt(sc);

            switch (choice) {
                case 1:
                    searchBook(library, sc);
                    break;
                case 2:
                    borrowBook(library, sc);
                    break;
                case 3:
                    returnBook(library, sc);
                    break;
                case 4:
                    calculateFine(library, sc);
                    break;
                case 5:
                    recordPayment(library, sc);
                    break;
                case 0:
                    System.out.println("Thank you. System closed.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);

        sc.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== LIBRARY MANAGEMENT SYSTEM (PRIMARY SCHOOL) =====");
        System.out.println("1. Search book");
        System.out.println("2. Borrow book");
        System.out.println("3. Return book");
        System.out.println("4. Calculate fine");
        System.out.println("5. Record fine payment");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void searchBook(Library library, Scanner sc) {
        System.out.print("Enter keyword (book title): ");
        String keyword = sc.nextLine().trim();

        Book book = library.searchBook(keyword);
        if (book == null) {
            System.out.println("Book not found.");
        } else {
            book.displayDetails();
        }
    }

    private static void borrowBook(Library library, Scanner sc) {
        System.out.print("Student ID (e.g. S001): ");
        String studentId = sc.nextLine().trim();
        System.out.print("Book ID (e.g. B001): ");
        String bookId = sc.nextLine().trim();

        Loan loan = library.borrowBook(studentId, bookId);
        if (loan == null) {
            System.out.println("Loan failed (student/book not found, or book out of stock).");
        } else {
            System.out.println("Loan successful.");
            System.out.println("Loan ID     : " + loan.getLoanId());
            System.out.println("Borrow date : " + loan.getBorrowDate());
            System.out.println("Due date    : " + loan.getDueDate());
        }
    }

    private static void returnBook(Library library, Scanner sc) {
        System.out.print("Loan ID: ");
        String loanId = sc.nextLine().trim();

        library.returnBook(loanId);
        System.out.println("Return processed for Loan " + loanId + ".");
    }

    private static void calculateFine(Library library, Scanner sc) {
        System.out.print("Loan ID: ");
        String loanId = sc.nextLine().trim();

        double fine = library.calculateFine(loanId);
        System.out.printf("Fine for Loan %s: RM%.2f%n", loanId, fine);
    }

    private static void recordPayment(Library library, Scanner sc) {
        System.out.print("Loan ID: ");
        String loanId = sc.nextLine().trim();
        System.out.print("Payment amount (RM): ");

        try {
            double amount = Double.parseDouble(sc.nextLine().trim());
            library.recordFinePayment(loanId, amount);
            System.out.println("Payment recorded.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount.");
        }
    }

    private static int readInt(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}