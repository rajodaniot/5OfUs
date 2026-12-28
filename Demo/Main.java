package Demo;

import Loan.AdminLoanGUI;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminLoanGUI().setVisible(true));
    }
}