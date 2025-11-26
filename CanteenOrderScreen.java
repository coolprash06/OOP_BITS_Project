import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Canteen ordering screen.
 * Uses MenuItem + Order + WalletPayment with the shared student wallet.
 * Also displays wallet balance and saves each paid order to orders.txt.
 */
public class CanteenOrderScreen extends JFrame
{
    private static int orderCounter = 1;

    private Wallet wallet;
    private Order currentOrder;
    private List<MenuItem> menuItems;

    private JList<String> menuList;
    private DefaultListModel<String> menuListModel;
    private JTextArea cartArea;
    private JLabel totalLabel;
    private JLabel walletLabel;
    private JTextField quantityField;

    public CanteenOrderScreen() {
        setTitle("Canteen Ordering");
        setSize(700, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        wallet = WalletContext.getStudentWallet();
        currentOrder = new Order(generateOrderId(), null);

        initialiseMenuItems();
        buildGui();

        refreshCart();
        updateWalletLabel();
        setVisible(true);
    }

    private String generateOrderId() {
        return "ORD-" + (orderCounter++);
    }

    // ---------------- GUI SETUP ----------------

    private void buildGui() {
        // ----- Top panel: title + wallet balance -----
        JLabel titleLabel = new JLabel("Canteen Ordering – Student");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        walletLabel = new JLabel();
        walletLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(titleLabel);
        topPanel.add(walletLabel);

        // ----- Left: menu list -----
        menuListModel = new DefaultListModel<String>();
        for (MenuItem item : menuItems) {
            menuListModel.addElement(item.toString());
        }
        menuList = new JList<String>(menuListModel);
        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane menuScroll = new JScrollPane(menuList);
        menuScroll.setBorder(BorderFactory.createTitledBorder("Menu Items"));

        // ----- Middle: quantity + buttons -----
        JPanel middlePanel = new JPanel();
        middlePanel.setLayout(new GridLayout(5, 1, 5, 5));

        JPanel qtyPanel = new JPanel();
        qtyPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField("1", 5);
        qtyPanel.add(quantityField);

        JButton addButton = new JButton("Add to Cart");
        JButton clearButton = new JButton("Clear Cart");
        JButton payButton = new JButton("Pay via Wallet");
        JButton backButton = new JButton("Back to Student Menu");

        middlePanel.add(qtyPanel);
        middlePanel.add(addButton);
        middlePanel.add(clearButton);
        middlePanel.add(payButton);

        // we’ll add backButton in a separate bottom panel

        // ----- Right: cart area -----
        cartArea = new JTextArea();
        cartArea.setEditable(false);
        JScrollPane cartScroll = new JScrollPane(cartArea);
        cartScroll.setBorder(BorderFactory.createTitledBorder("Current Order"));

        totalLabel = new JLabel("Total: 0.0 AED");
        totalLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(cartScroll, BorderLayout.CENTER);
        rightPanel.add(totalLabel, BorderLayout.SOUTH);

        // ----- Bottom: back button -----
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(backButton);

        // ----- Layout -----
        setLayout(new BorderLayout(10, 10));
        add(topPanel, BorderLayout.NORTH);
        add(menuScroll, BorderLayout.WEST);
        add(middlePanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // ----- Actions -----
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleAddToCart();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentOrder.clearItems();
                refreshCart();
            }
        });

        payButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handlePayment();
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new StudentMenuScreen();
                dispose();
            }
        });
    }

    // --------------- MENU INITIALISATION ---------------

    private void initialiseMenuItems() {
        menuItems = new ArrayList<MenuItem>();

        // Simple hard-coded demo menu
        menuItems.add(new FoodItem(1, "Veg Sandwich", 10.0, "Snack", true, false));
        menuItems.add(new FoodItem(2, "Chicken Burger", 15.0, "Snack", false, true));
        menuItems.add(new FoodItem(3, "Paneer Thali", 20.0, "Main", true, false));
        menuItems.add(new DrinkItem(4, "Cold Coffee", 8.0, "Drink", true, false));
        menuItems.add(new DrinkItem(5, "Lemon Juice", 6.0, "Drink", true, true));
    }

    // --------------- CART & PAYMENT LOGIC ---------------

    private void handleAddToCart() {
        int index = menuList.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select an item from the menu.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String qtyText = quantityField.getText().trim();
        int qty;
        try {
            qty = Integer.parseInt(qtyText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Quantity must be a number.",
                    "Invalid Quantity",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (qty <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Quantity must be positive.",
                    "Invalid Quantity",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        MenuItem item = menuItems.get(index);

        try {
            currentOrder.addItem(item, qty);
            refreshCart();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCart() {
        StringBuilder sb = new StringBuilder();
        List<MenuItem> items = currentOrder.getItems();
        List<Integer> quantities = currentOrder.getQuantities();

        if (items.isEmpty()) {
            sb.append("Cart is empty.");
        } else {
            for (int i = 0; i < items.size(); i++) {
                MenuItem item = items.get(i);
                int q = quantities.get(i);
                sb.append(item.getItemName())
                  .append(" x ")
                  .append(q)
                  .append(" = ")
                  .append(item.getUnitPrice() * q)
                  .append(" AED\n");
            }
        }
        cartArea.setText(sb.toString());
        totalLabel.setText("Total: " + currentOrder.calculateBillAmount() + " AED");
    }

    private void handlePayment() {
        double total = currentOrder.calculateBillAmount();
        if (total <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Your cart is empty.",
                    "No Items",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Pay " + total + " AED from wallet?",
                "Confirm Payment",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        WalletPayment payment = new WalletPayment(wallet);

        try {
            payment.pay(currentOrder);
            updateWalletLabel();
            saveOrderToFile(currentOrder, total);

            JOptionPane.showMessageDialog(this,
                    "Payment successful. Order ID: " + currentOrder.getOrderId(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            // Start a fresh order
            currentOrder = new Order(generateOrderId(), null);
            refreshCart();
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

    // --------------- HELPER METHODS ---------------

    private void updateWalletLabel() {
        walletLabel.setText("Wallet Balance: " + wallet.getBalance() + " AED");
    }

    private void saveOrderToFile(Order order, double totalAmount) {
        FileWriter writer = null;
        try {
            writer = new FileWriter("orders.txt", true); // append mode
            String line = order.getOrderId() + "|" +
                          totalAmount + "|" +
                          LocalDateTime.now();
            writer.write(line);
            writer.write(System.lineSeparator());
        } catch (IOException e) {
            // For demo: just show a warning but don't block the app
            JOptionPane.showMessageDialog(this,
                    "Order paid, but could not write to orders.txt: " + e.getMessage(),
                    "File Warning",
                    JOptionPane.WARNING_MESSAGE);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    // ignore
                }
            }
        }
    }
}
