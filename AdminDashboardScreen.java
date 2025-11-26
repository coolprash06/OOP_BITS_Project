import javax.swing.*;
import java.awt.*;

/**
 * AdminDashboardScreen
 * --------------------
 * From here Admin can:
 *  - View Canteen Orders / Queue   (CanteenStaffScreen)
 *  - Manage Catering Requests      (CateringAdminScreen)
 *  - View Feedback                 (FeedbackAdminScreen)
 */
public class AdminDashboardScreen extends JFrame {

    private JButton btnViewOrders;
    private JButton btnManageCatering;
    private JButton btnViewFeedback;
    private JButton btnClose;

    public AdminDashboardScreen() {
        setTitle("Admin Dashboard – Campus Café");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("Admin Dashboard – Campus Café");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        btnViewOrders = new JButton("View Canteen Orders / Queue");
        btnManageCatering = new JButton("Manage Catering Requests");
        btnViewFeedback = new JButton("View Feedback");
        btnClose = new JButton("Close");

        centerPanel.add(btnViewOrders);
        centerPanel.add(btnManageCatering);
        centerPanel.add(btnViewFeedback);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);

        // ---- Button actions ----

        // 1) Canteen orders queue (CanteenStaffScreen)
        btnViewOrders.addActionListener(e -> {
            try {
                CanteenStaffScreen staffScreen = new CanteenStaffScreen();
                staffScreen.setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(
                        this,
                        "Error opening Canteen Staff screen:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // 2) Catering requests (CateringAdminScreen)
        btnManageCatering.addActionListener(e -> {
            try {
                CateringAdminScreen cas = new CateringAdminScreen();
                cas.setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(
                        this,
                        "Error opening Catering Admin screen:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // 3) Feedback admin view (FeedbackAdminScreen)
        btnViewFeedback.addActionListener(e -> {
            try {
                FeedbackAdminScreen fas = new FeedbackAdminScreen();
                fas.setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(
                        this,
                        "Error opening Feedback Admin screen:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // 4) Close dashboard
        btnClose.addActionListener(e -> dispose());
    }
}
