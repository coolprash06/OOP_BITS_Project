import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Main menu for Campus Café system.
 * Buttons:
 *  - Continue as Student (Demo)
 *  - Admin Login
 *  - Exit
 */
public class MainMenuScreen extends JFrame {

    public MainMenuScreen() {
        setTitle("Campus Café – Main Menu");
        setSize(450, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Campus Café Ordering & Food Management");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 60, 10, 60));

        JButton btnStudent = new JButton("Continue as Student (Demo)");
        JButton btnAdmin  = new JButton("Admin Login");
        JButton btnExit   = new JButton("Exit");

        // Student (demo) → opens StudentMenuScreen
        btnStudent.addActionListener(e -> {
            StudentMenuScreen sms = new StudentMenuScreen();
            sms.setVisible(true);
            // optional: dispose();  // if you want to close main menu
        });

        // 🔴 ADMIN LOGIN BUTTON – this MUST open AdminLoginScreen
        btnAdmin.addActionListener(e -> {
            AdminLoginScreen als = new AdminLoginScreen();
            als.setVisible(true);
        });

        // Exit
        btnExit.addActionListener(e -> System.exit(0));

        buttonPanel.add(btnStudent);
        buttonPanel.add(btnAdmin);
        buttonPanel.add(btnExit);

        add(buttonPanel, BorderLayout.CENTER);
    }
}
