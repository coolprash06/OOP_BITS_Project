import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Staff view for canteen orders (queue management).
 * Reads orders from orders.txt and statuses from order_status.txt.
 */
public class CanteenStaffScreen extends JFrame {

    // ---------- Inner model class ----------
    private static class OrderRecord {
        String id;
        double total;
        LocalDateTime time;
        String status;   // PENDING / COMPLETED

        OrderRecord(String id, double total, LocalDateTime time, String status) {
            this.id = id;
            this.total = total;
            this.time = time;
            this.status = status;
        }
    }

    // ---------- UI components ----------
    private JList<String> orderList;
    private DefaultListModel<String> listModel;
    private JTextArea detailsArea;
    private JComboBox<String> filterCombo;
    private JLabel summaryLabel;

    private JButton btnViewDetails;
    private JButton btnMarkPending;
    private JButton btnMarkCompleted;
    private JButton btnRefresh;
    private JButton btnClose;

    // ---------- Data ----------
    private java.util.List<OrderRecord> allOrders = new ArrayList<>();
    private java.util.List<OrderRecord> filteredOrders = new ArrayList<>();
    private Map<String, String> statusMap = new HashMap<>();  // orderId -> status

    private static final String ORDERS_FILE = "orders.txt";
    private static final String STATUS_FILE = "order_status.txt";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_COMPLETED = "COMPLETED";

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    public CanteenStaffScreen() {
        setTitle("Canteen Orders – Staff Queue");
        setSize(800, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        initComponents();
        loadStatusMap();
        loadOrdersFromFile();
        applyFilterAndRefreshList();
    }

    // ---------- UI Layout ----------
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Top: filter + summary
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterCombo = new JComboBox<>(new String[] { "All Orders", "Today Only" });
        filterCombo.addActionListener(e -> applyFilterAndRefreshList());
        filterPanel.add(new JLabel("Filter:"));
        filterPanel.add(filterCombo);
        topPanel.add(filterPanel, BorderLayout.WEST);

        summaryLabel = new JLabel("No orders loaded yet.");
        topPanel.add(summaryLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center: list on left, details on right
        listModel = new DefaultListModel<>();
        orderList = new JList<>(listModel);
        orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedOrderDetails();
            }
        });

        JScrollPane listScroll = new JScrollPane(orderList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Orders (queue)"));

        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setBorder(BorderFactory.createTitledBorder("Order Details"));

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.add(listScroll);
        centerPanel.add(detailsScroll);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom: buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));

        btnViewDetails = new JButton("View Details");
        btnMarkPending = new JButton("Mark as PENDING");
        btnMarkCompleted = new JButton("Mark as COMPLETED");
        btnRefresh = new JButton("Refresh");
        btnClose = new JButton("Close");

        bottomPanel.add(btnViewDetails);
        bottomPanel.add(btnMarkPending);
        bottomPanel.add(btnMarkCompleted);
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnClose);

        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        btnViewDetails.addActionListener(e -> showSelectedOrderDetails());
        btnMarkPending.addActionListener(e -> updateSelectedOrderStatus(STATUS_PENDING));
        btnMarkCompleted.addActionListener(e -> updateSelectedOrderStatus(STATUS_COMPLETED));
        btnRefresh.addActionListener(e -> {
            loadStatusMap();
            loadOrdersFromFile();
            applyFilterAndRefreshList();
        });
        btnClose.addActionListener(e -> dispose());
    }

    // ---------- Load/save status map ----------
    private void loadStatusMap() {
        statusMap.clear();
        File f = new File(STATUS_FILE);
        if (!f.exists()) {
            return; // no statuses yet, everything will be PENDING by default
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    String id = parts[0].trim();
                    String st = parts[1].trim();
                    if (!st.equals(STATUS_PENDING) && !st.equals(STATUS_COMPLETED)) {
                        st = STATUS_PENDING;
                    }
                    statusMap.put(id, st);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading order_status.txt:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveStatusMap() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(STATUS_FILE))) {
            for (Map.Entry<String, String> entry : statusMap.entrySet()) {
                bw.write(entry.getKey() + "|" + entry.getValue());
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error saving order_status.txt:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Load orders ----------
    private void loadOrdersFromFile() {
        allOrders.clear();

        File f = new File(ORDERS_FILE);
        if (!f.exists()) {
            detailsArea.setText("orders.txt not found.\nNo canteen orders have been placed yet.");
            listModel.clear();
            summaryLabel.setText("No orders found.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\|");
                if (parts.length < 3) continue; // invalid line

                String id = parts[0].trim();
                double total = 0.0;
                try {
                    total = Double.parseDouble(parts[1].trim());
                } catch (NumberFormatException ex) {
                    // skip if total cannot be parsed
                    continue;
                }

                LocalDateTime time;
                try {
                    time = LocalDateTime.parse(parts[2].trim());
                } catch (Exception ex) {
                    // if timestamp parsing fails, set now (not ideal, but avoids crash)
                    time = LocalDateTime.now();
                }

                String status = statusMap.getOrDefault(id, STATUS_PENDING);
                allOrders.add(new OrderRecord(id, total, time, status));
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading orders.txt:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Sort by time (oldest first -> queue style)
        allOrders.sort(Comparator.comparing(o -> o.time));
    }

    // ---------- Filtering & list refresh ----------
    private void applyFilterAndRefreshList() {
        filteredOrders.clear();

        boolean todayOnly = filterCombo.getSelectedIndex() == 1;
        LocalDate today = LocalDate.now();

        for (OrderRecord rec : allOrders) {
            if (todayOnly) {
                if (rec.time.toLocalDate().equals(today)) {
                    filteredOrders.add(rec);
                }
            } else {
                filteredOrders.add(rec);
            }
        }

        // Update JList
        listModel.clear();
        for (OrderRecord rec : filteredOrders) {
            String display = buildListLine(rec);
            listModel.addElement(display);
        }

        updateSummaryLabel();
        detailsArea.setText("Select an order from the list to see details.");
    }

    private String buildListLine(OrderRecord rec) {
        String timeStr = rec.time.format(DISPLAY_FORMAT);
        return rec.id + " | " + rec.total + " AED | " + timeStr + " | " + rec.status;
    }

    private void updateSummaryLabel() {
        int total = filteredOrders.size();
        int pending = 0;
        int completed = 0;
        for (OrderRecord rec : filteredOrders) {
            if (STATUS_COMPLETED.equals(rec.status)) {
                completed++;
            } else {
                pending++;
            }
        }
        summaryLabel.setText("Total: " + total +
                "   Pending: " + pending +
                "   Completed: " + completed);
    }

    // ---------- Details & status update ----------
    private void showSelectedOrderDetails() {
        int index = orderList.getSelectedIndex();
        if (index < 0 || index >= filteredOrders.size()) {
            detailsArea.setText("Select an order from the list to view details.");
            return;
        }

        OrderRecord rec = filteredOrders.get(index);
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(rec.id).append("\n");
        sb.append("Total Amount: ").append(rec.total).append(" AED\n");
        sb.append("Time: ").append(rec.time.format(DISPLAY_FORMAT)).append("\n");
        sb.append("Status: ").append(rec.status).append("\n\n");

        if (STATUS_COMPLETED.equals(rec.status)) {
            sb.append("Queue Info: This order has been SERVED / COMPLETED.\n");
        } else {
            sb.append("Queue Info: This order is still in the PENDING queue.\n");
        }

        sb.append("\nNote: For demo, items are not shown individually.\n")
          .append("You are viewing the queue based on orders.txt.");

        detailsArea.setText(sb.toString());
    }

    private void updateSelectedOrderStatus(String newStatus) {
        int index = orderList.getSelectedIndex();
        if (index < 0 || index >= filteredOrders.size()) {
            JOptionPane.showMessageDialog(this,
                    "Please select an order first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        OrderRecord rec = filteredOrders.get(index);
        rec.status = newStatus;
        statusMap.put(rec.id, newStatus);
        saveStatusMap();

        // Refresh the display lines (so status text updates)
        applyFilterAndRefreshList();

        // Keep same index selected if possible
        if (index < listModel.size()) {
            orderList.setSelectedIndex(index);
        }

        showSelectedOrderDetails();
    }
}
