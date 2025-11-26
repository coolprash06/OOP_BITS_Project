import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class StudentMenuScreen extends JFrame
{
    public StudentMenuScreen() {
        setTitle("Student Menu – Campus Café");
        setSize(420, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JLabel titleLabel = new JLabel("Student Menu");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JButton canteenButton   = new JButton("Canteen Ordering");
        JButton walletButton    = new JButton("Wallet");
        JButton feedbackButton  = new JButton("Give Feedback");
        JButton cateringButton  = new JButton("Event Catering (Clubs)");
        JButton backButton      = new JButton("Back to Main Menu");

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(mainPanel);

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.add(canteenButton);
        panel.add(walletButton);
        panel.add(feedbackButton);
        panel.add(cateringButton);
        panel.add(backButton);
        mainPanel.add(panel, BorderLayout.CENTER);

        // Event handlers
        canteenButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new CanteenOrderScreen();
                dispose();
            }
        });

        walletButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new WalletScreen();
                dispose();
            }
        });

        feedbackButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new FeedbackScreen();
                dispose();
            }
        });

        cateringButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new CateringRequestScreen();
                dispose();
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new MainMenuScreen();
                dispose();
            }
        });

        setVisible(true);
    }
}
