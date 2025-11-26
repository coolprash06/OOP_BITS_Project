import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

/**
 * Admin screen to view, approve and reject catering requests.
 * Works with records stored in catering.txt
 *
 * File format (one per line):
 *   ID|EventName|Date|Time|Venue|Attendees|Items|Status|Timestamp
 *
 * Example:
 *   CAT-1|Hackathon|07-Sep-2026|8:00-10:00|Audi|50|Veg Sandwich Box (10 pcs) x 1|PENDING|2025-11-26T09:00
 */
public class CateringAdminScreen extends JFrame {

    private DefaultListModel<String> listModel;
    private JList<String> requestList;
    private java.util.List<String> allLines = new ArrayList<String>();

    public CateringAdminScreen() {
        setTitle("Admin – Manage Catering Requests");
        setSize(750, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        buildGui();
        loadRequests();

        setVisible(true);
    }

    private void buildGui() {
        listModel = new DefaultListModel<String>();
        requestList = new JList<String>(listModel);
        requestList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(requestList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Catering Requests (ID | Event | Date | Status)"));

        JButton btnViewDetails = new JButton("View Details");
        JButton btnApprove     = new JButton("Approve");
        JButton btnReject      = new JButton("Reject");
        JButton btnRefresh     = new JButton("Refresh");
        JButton btnClose       = new JButton("Close");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnViewDetails);
        buttonPanel.add(btnApprove);
        buttonPanel.add(btnReject);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClose);

        getContentPane().setLayout(new BorderLayout(10, 10));
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        // ---- Actions ----
        btnViewDetails.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleViewDetails();
            }
        });

        btnApprove.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleChangeStatus("APPROVED");
            }
        });

        btnReject.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleChangeStatus("REJECTED");
            }
        });

        btnRefresh.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadRequests();
            }
        });

        btnClose.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    /**
     * Load all requests from catering.txt into the list.
     */
    private void loadRequests() {
        listModel.clear();
        allLines.clear();

        File f = new File("catering.txt");
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this,
                    "No catering.txt file found yet.\nSubmit at least one request from the student side.",
                    "No Data",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(f));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().length() == 0) continue;
                allLines.add(line);

                // Safely split the record
                String[] parts = line.split("\\|");
                String id    = parts.length > 0 ? parts[0] : "UNKNOWN_ID";
                String event = parts.length > 1 ? parts[1] : "UNKNOWN_EVENT";
                String date  = parts.length > 2 ? parts[2] : "?";
                String status = parts.length > 7 ? parts[7] : "PENDING";

                String display = id + " | " + event + " | " + date + " | " + status;
                listModel.addElement(display);
            }

            if (allLines.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No catering requests found in catering.txt.",
                        "No Requests",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading catering.txt: " + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException ex) { /* ignore */ }
            }
        }
    }

    /**
     * Show full record in a dialog.
     */
    private void handleViewDetails() {
        int index = requestList.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a request first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String line = allLines.get(index);
        String[] parts = line.split("\\|");

        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(parts.length > 0 ? parts[0] : "").append("\n");
        sb.append("Event: ").append(parts.length > 1 ? parts[1] : "").append("\n");
        sb.append("Date: ").append(parts.length > 2 ? parts[2] : "").append("\n");
        sb.append("Time: ").append(parts.length > 3 ? parts[3] : "").append("\n");
        sb.append("Venue: ").append(parts.length > 4 ? parts[4] : "").append("\n");
        sb.append("Attendees: ").append(parts.length > 5 ? parts[5] : "").append("\n");
        sb.append("Items: ").append(parts.length > 6 ? parts[6] : "").append("\n");
        sb.append("Status: ").append(parts.length > 7 ? parts[7] : "").append("\n");
        sb.append("Created: ").append(parts.length > 8 ? parts[8] : "").append("\n");

        JTextArea area = new JTextArea(sb.toString(), 10, 40);
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);

        JOptionPane.showMessageDialog(this, sp, "Catering Request Details", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Change status to APPROVED or REJECTED, then save back to file.
     */
    private void handleChangeStatus(String newStatus) {
        int index = requestList.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a request first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String line = allLines.get(index);
        String[] parts = line.split("\\|");
        if (parts.length < 8) {
            JOptionPane.showMessageDialog(this,
                    "This record is not in the expected format and cannot be updated.",
                    "Format Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String oldStatus = parts[7];
        if (oldStatus.equalsIgnoreCase(newStatus)) {
            JOptionPane.showMessageDialog(this,
                    "Request is already " + newStatus + ".",
                    "No Change",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Change status from " + oldStatus + " to " + newStatus + "?",
                "Confirm Status Change",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        parts[7] = newStatus;
        String updatedLine = joinWithPipe(parts);
        allLines.set(index, updatedLine);

        // Write full list back to file
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter("catering.txt", false));
            for (String rec : allLines) {
                writer.write(rec);
                writer.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error writing to catering.txt: " + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException ex) { /* ignore */ }
            }
        }

        JOptionPane.showMessageDialog(this,
                "Status updated to " + newStatus + ".",
                "Status Changed",
                JOptionPane.INFORMATION_MESSAGE);

        loadRequests(); // refresh list so status text updates
    }

    private String joinWithPipe(String[] parts) {
        if (parts == null || parts.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append("|");
            sb.append(parts[i]);
        }
        return sb.toString();
    }
}
