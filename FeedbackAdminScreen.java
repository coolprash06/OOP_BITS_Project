import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FeedbackAdminScreen
 * -------------------
 * Admin view for feedback.txt
 * - Left: list of feedback entries
 * - Right: full details of selected entry
 */
public class FeedbackAdminScreen extends JFrame {

    // Simple holder class for one feedback record
    private static class FeedbackRecord {
        String id;
        String studentId;
        String category;
        int rating;
        String comments;
        String timestamp;
    }

    private JList<String> feedbackList;
    private DefaultListModel<String> listModel;
    private JTextArea detailsArea;

    private List<FeedbackRecord> feedbackData = new ArrayList<>();

    public FeedbackAdminScreen() {
        setTitle("Feedback Management – Admin View");
        setSize(800, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        initComponents();
        loadFeedbackFromFile();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("Feedback Records (from feedback.txt)");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(titleLabel, BorderLayout.NORTH);

        // ----- centre: list (left) + details (right) -----
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left: list of feedback entries
        listModel = new DefaultListModel<>();
        feedbackList = new JList<>(listModel);
        feedbackList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane listScroll = new JScrollPane(feedbackList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Feedback Entries"));
        centerPanel.add(listScroll);

        // Right: details area
        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setBorder(BorderFactory.createTitledBorder("Feedback Details"));
        centerPanel.add(detailsScroll);

        add(centerPanel, BorderLayout.CENTER);

        // ----- bottom buttons -----
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnViewDetails = new JButton("View Details");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnClose = new JButton("Close");

        bottomPanel.add(btnViewDetails);
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnClose);

        add(bottomPanel, BorderLayout.SOUTH);

        // List selection -> update details immediately
        feedbackList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedFeedback();
            }
        });

        // Buttons
        btnViewDetails.addActionListener(e -> showSelectedFeedback());
        btnRefresh.addActionListener(e -> loadFeedbackFromFile());
        btnClose.addActionListener(e -> dispose());
    }

    /**
     * Reads feedback.txt and fills feedbackData + listModel.
     * Format expected (6 fields, '|' separated):
     *   id | studentId | category | rating | comments | timestamp
     * Older lines with fewer fields are handled safely.
     * "-1" or empty values are treated as "no data".
     */
    private void loadFeedbackFromFile() {
        feedbackData.clear();
        listModel.clear();
        detailsArea.setText("");

        File file = new File("feedback.txt");
        if (!file.exists()) {
            JOptionPane.showMessageDialog(
                    this,
                    "feedback.txt not found in project folder.",
                    "File not found",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNo = 0;

            while ((line = br.readLine()) != null) {
                lineNo++;
                line = line.trim();
                if (line.isEmpty()) continue;        // skip blank lines

                String[] parts = line.split("\\|", -1);   // keep empty fields

                if (parts.length < 4) {
                    // Not enough information – skip safely
                    System.err.println("Skipping malformed feedback line " +
                            lineNo + ": " + line);
                    continue;
                }

                FeedbackRecord fr = new FeedbackRecord();
                fr.id        = parts[0].trim();
                fr.studentId = (parts.length > 1) ? parts[1].trim() : "UNKNOWN";
                fr.category  = (parts.length > 2) ? parts[2].trim() : "UNKNOWN";

                // rating
                try {
                    fr.rating = Integer.parseInt(parts[3].trim());
                } catch (Exception ex) {
                    fr.rating = 0;
                }

                // Check if we have the new 10-field format or the old 6-field format
                if (parts.length >= 10) {
                    // New format:
                    // 0:id, 1:studentId, 2:category, 3:rating,
                    // 4:taste, 5:hygiene, 6:price, 7:variety,
                    // 8:timestamp, 9:comments

                    // timestamp
                    fr.timestamp = parts[8].trim();

                    // comments
                    fr.comments = parts[9].trim();

                } else {
                    // Old format (fallback):
                    // 0:id, 1:studentId, 2:category, 3:rating, 4:comments, 5:timestamp

                    // comments
                    if (parts.length > 4) {
                        fr.comments = parts[4].trim();
                    } else {
                        fr.comments = "";
                    }

                    // timestamp
                    if (parts.length > 5) {
                        fr.timestamp = parts[5].trim();
                    } else {
                        fr.timestamp = "";
                    }
                }

                feedbackData.add(fr);

                // Prepare a short preview for the list
                String commentPreview;
                if (fr.comments == null ||
                    fr.comments.trim().isEmpty() ||
                    fr.comments.equals("-1")) {
                    commentPreview = "(no comment)";
                } else {
                    commentPreview = fr.comments;
                }

                String listText = fr.id + " | " + fr.category +
                        " | Rating: " + fr.rating + " | " + commentPreview;

                listModel.addElement(listText);
            }

            if (!feedbackData.isEmpty()) {
                feedbackList.setSelectedIndex(0);
            } else {
                detailsArea.setText("No feedback records found in feedback.txt.");
            }

        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error reading feedback.txt:\n" + ex.getMessage(),
                    "I/O Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Shows details of currently selected feedback entry in the right text area.
     * Handles "-1" and empty values as "no data".
     */
    private void showSelectedFeedback() {
        int index = feedbackList.getSelectedIndex();
        if (index < 0 || index >= feedbackData.size()) {
            return;
        }

        FeedbackRecord fr = feedbackData.get(index);

        String comments = fr.comments;
        if (comments == null ||
            comments.trim().isEmpty() ||
            comments.equals("-1")) {
            comments = "(no comments provided)";
        }

        String timeText = fr.timestamp;
        if (timeText == null ||
            timeText.trim().isEmpty() ||
            timeText.equals("-1")) {
            timeText = "(not recorded)";
        }

        // If timestamp looks like 2025-11-26T11:50:11.228032400 -> make it nicer
        if (timeText.contains("T")) {
            timeText = timeText.replace('T', ' ');
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Feedback ID : ").append(fr.id).append("\n");
        sb.append("Student ID  : ").append(fr.studentId).append("\n");
        sb.append("Category    : ").append(fr.category).append("\n");
        sb.append("Rating      : ").append(fr.rating).append("/5").append("\n");
        sb.append("Timestamp   : ").append(timeText).append("\n\n");
        sb.append("Comments:\n").append(comments);

        detailsArea.setText(sb.toString());
        detailsArea.setCaretPosition(0);
    }
}
