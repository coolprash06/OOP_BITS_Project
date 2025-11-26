import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminLoginScreen extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    // Hard-coded demo credentials
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    public AdminLoginScreen() {
        setTitle("Admin Login – Campus Café");
        setSize(380, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        // --- Title ---
        JLabel titleLabel = new JLabel("Admin Login");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        // --- Form labels + fields ---
        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");

        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; 
        gbc.gridy = 0;
        formPanel.add(userLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0; 
        gbc.gridy = 1;
        formPanel.add(passLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        // --- Buttons ---
        JButton btnLogin = new JButton("Login");
        JButton btnBack  = new JButton("Back to Main Menu");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnBack);

        // --- Root layout ---
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(titleLabel, BorderLayout.NORTH);
        root.add(formPanel, BorderLayout.CENTER);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);

        // --------- Button actions ---------

        // Login button: check credentials and open AdminDashboardScreen
        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String user = usernameField.getText().trim();
                String pass = new String(passwordField.getPassword());

                if (ADMIN_USER.equals(user) && ADMIN_PASS.equals(pass)) {
                    JOptionPane.showMessageDialog(
                        AdminLoginScreen.this,
                        "Login successful.\nWelcome Admin!",
                        "Welcome",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    try {
                        AdminDashboardScreen dashboard = new AdminDashboardScreen();
                        dashboard.setVisible(true);
                        dispose(); // close login window
                    } catch (Throwable ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(
                            AdminLoginScreen.this,
                            "Error opening Admin Dashboard:\n" + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                } else {
                    JOptionPane.showMessageDialog(
                        AdminLoginScreen.this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        // Back to main menu
        btnBack.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                try {
                    MainMenuScreen mainMenu = new MainMenuScreen();
                    mainMenu.setVisible(true);
                } catch (Throwable ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                        AdminLoginScreen.this,
                        "Error opening Main Menu:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
    }
}
