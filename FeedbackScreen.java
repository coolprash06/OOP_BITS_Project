import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.List;

public class FeedbackScreen extends JFrame
{
    private JComboBox<FeedbackCategory> categoryCombo;
    private JComboBox<String> ratingCombo;
    private JTextArea commentsArea;

    private FeedbackManager feedbackManager;

    public FeedbackScreen() {
        setTitle("Feedback – Campus Café");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        feedbackManager = FeedbackContext.getFeedbackManager();

        buildGui();
        setVisible(true);
    }

    private void buildGui() {
        // Title
        JLabel titleLabel = new JLabel("Submit Feedback");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Category
        JLabel categoryLabel = new JLabel("Category:");
        categoryCombo = new JComboBox<FeedbackCategory>(FeedbackCategory.values());

        // Rating
        JLabel ratingLabel = new JLabel("Rating (1–5):");
        ratingCombo = new JComboBox<String>(new String[] {"1", "2", "3", "4", "5"});

        // Comments
        JLabel commentsLabel = new JLabel("Comments:");
        commentsArea = new JTextArea(5, 30);
        JScrollPane commentsScroll = new JScrollPane(commentsArea);

        // Buttons
        JButton submitButton = new JButton("Submit Feedback");
        JButton viewButton = new JButton("View Submitted Feedback");
        JButton backButton = new JButton("Back to Student Menu");

        // Layout form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(categoryLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(categoryCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(ratingLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(ratingCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(commentsLabel, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(commentsScroll, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(submitButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(backButton);

        // Main layout
        setLayout(new BorderLayout(10, 10));
        add(titleLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Actions
        submitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleSubmit();
            }
        });

        viewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleViewFeedback();
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new StudentMenuScreen();
                dispose();
            }
        });
    }

    // ----------------- Logic -----------------

    private void handleSubmit() {
        FeedbackCategory category = (FeedbackCategory) categoryCombo.getSelectedItem();
        String ratingStr = (String) ratingCombo.getSelectedItem();
        String comments = commentsArea.getText().trim();

        if (comments.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your comments.",
                    "Comments required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int rating;
        try {
            rating = Integer.parseInt(ratingStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid rating.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String id = FeedbackContext.generateFeedbackId();
            // demo student id "STUDENT_DEMO"
            Feedback fb = new Feedback(id, "STUDENT_DEMO",
                    category, rating, comments);

            feedbackManager.addFeedback(fb);

            // save to file (simple text log)
            try {
                feedbackManager.saveToFile("feedback.txt");
            } catch (IOException ioEx) {
                JOptionPane.showMessageDialog(this,
                        "Feedback saved in memory, but could not write to file: "
                                + ioEx.getMessage(),
                        "File Error",
                        JOptionPane.WARNING_MESSAGE);
            }

            JOptionPane.showMessageDialog(this,
                    "Thank you! Your feedback has been submitted.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            commentsArea.setText("");
            ratingCombo.setSelectedIndex(4); // default 5
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleViewFeedback() {
        List<Feedback> list = feedbackManager.getAllFeedback();
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No feedback submitted yet.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Feedback f : list) {
            sb.append(f.toString()).append("\n\n");
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(450, 300));

        JOptionPane.showMessageDialog(this,
                scrollPane,
                "Submitted Feedback (demo view)",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
