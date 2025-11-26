import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Wallet screen for the demo student.
 * Uses WalletContext.getStudentWallet() so that
 * other screens (like CanteenOrderScreen) share the same wallet.
 */
public class WalletScreen extends JFrame
{
    // Shared wallet for the demo student
    private Wallet demoWallet = WalletContext.getStudentWallet();

    private JLabel balanceLabel;
    private JTextArea txArea;

    public WalletScreen() {
        setTitle("Wallet – Campus Café");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // --- Top panel: balance ---
        JLabel titleLabel = new JLabel("Student Wallet");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        balanceLabel = new JLabel();
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        updateBalanceLabel();

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(titleLabel);
        topPanel.add(balanceLabel);

        // --- Center: transactions area ---
        txArea = new JTextArea();
        txArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(txArea);
        refreshTransactions();

        // --- Bottom: buttons ---
        JButton topUpButton = new JButton("Top-up Wallet");
        JButton simulatePaymentButton = new JButton("Simulate Canteen Payment (25 AED)");
        JButton backButton = new JButton("Back to Student Menu");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(1, 3, 10, 10));
        buttonPanel.add(topUpButton);
        buttonPanel.add(simulatePaymentButton);
        buttonPanel.add(backButton);

        // --- Layout for whole screen ---
        setLayout(new BorderLayout(10, 10));
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // --- Button actions ---

        topUpButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleTopUp();
            }
        });

        simulatePaymentButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleSimulatedPayment();
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new StudentMenuScreen();
                dispose();
            }
        });

        setVisible(true);
    }

    // ----------------- helper methods -----------------

    private void updateBalanceLabel() {
        balanceLabel.setText("Current Balance: " + demoWallet.getBalance() + " AED");
    }

    private void refreshTransactions() {
        StringBuilder sb = new StringBuilder();
        List<Transaction> list = demoWallet.getTransactions();
        if (list.isEmpty()) {
            sb.append("No transactions yet.");
        } else {
            for (Transaction t : list) {
                sb.append(t.toString()).append("\n");
            }
        }
        txArea.setText(sb.toString());
    }

    private void handleTopUp() {
        String input = JOptionPane.showInputDialog(this,
                "Enter amount to top-up:",
                "Top-up Wallet",
                JOptionPane.PLAIN_MESSAGE);

        if (input == null) {
            return; // user cancelled
        }

        try {
            double amount = Double.parseDouble(input);
            demoWallet.credit(amount, "Wallet top-up by student");
            updateBalanceLabel();
            refreshTransactions();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid number.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        } catch (InvalidAmountException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Amount",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSimulatedPayment() {
        // For demo: pretend we are paying for a canteen order of 25 AED
        double amount = 25.0;
        Payable dummyPayable = new Payable() {
            public double getAmountToPay() {
                return amount;
            }
            public String getPayerId() {
                return demoWallet.getOwnerId();
            }
        };

        WalletPayment payment = new WalletPayment(demoWallet);

        try {
            payment.pay(dummyPayable);
            updateBalanceLabel();
            refreshTransactions();
            JOptionPane.showMessageDialog(this,
                    "Payment of " + amount + " AED successful (demo).",
                    "Payment Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidAmountException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Amount",
                    JOptionPane.ERROR_MESSAGE);
        } catch (InsufficientBalanceException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Insufficient Balance",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
