import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple JDBC helper class.
 * 
 * NOTE:
 *  - This class is OPTIONAL at runtime. If database is not available,
 *    methods will catch exceptions and print messages, but your project
 *    will still run using the in-memory objects and file handling.
 *
 *  - You MUST change DB_URL, DB_USER, DB_PASSWORD to match your MySQL setup.
 */
public class DatabaseManager
{
    // TODO: change these to match your actual database configuration
    private static final String DB_URL = "jdbc:mysql://localhost:3306/campus_cafe";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";

    // ----------------- DRIVER LOADING -----------------

    static {
        try {
            // MySQL 8+ driver class
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("JDBC driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC driver not found. Database features may not work.");
        }
    }

    // ----------------- CONNECTION HELPER -----------------

    /**
     * Returns a new database connection.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // ----------------- MENU ITEMS (CANTEEN) -----------------

    /**
     * Loads all menu items from the 'menu' table.
     * 
     * Expected table structure (example):
     *  menu(id INT, name VARCHAR, price DOUBLE, category VARCHAR)
     */
    public static List<MenuItem> loadMenuItems() {
        List<MenuItem> items = new ArrayList<MenuItem>();

        String sql = "SELECT id, name, price, category FROM menu";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                String category = rs.getString("category");

                MenuItem item = new MenuItem(id, name, price, category);
                items.add(item);
            }
        } catch (SQLException e) {
            System.out.println("Error loading menu items from database: " + e.getMessage());
        } finally {
            // close resources manually (BlueJ safe)
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) { }
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) { }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) { }
        }

        return items;
    }

    /**
     * Inserts a new menu item into the 'menu' table.
     */
    public static void insertMenuItem(MenuItem item) {
        String sql = "INSERT INTO menu (id, name, price, category) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, item.getItemId());
            stmt.setString(2, item.getItemName());
            stmt.setDouble(3, item.getUnitPrice());
            stmt.setString(4, item.getCategory());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error inserting menu item: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) { }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) { }
        }
    }

    /**
     * Updates price + category of an existing menu item.
     */
    public static void updateMenuItem(MenuItem item) {
        String sql = "UPDATE menu SET name = ?, price = ?, category = ? WHERE id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, item.getItemName());
            stmt.setDouble(2, item.getUnitPrice());
            stmt.setString(3, item.getCategory());
            stmt.setInt(4, item.getItemId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating menu item: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) { }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) { }
        }
    }

    /**
     * Deletes a menu item from the database.
     */
    public static void deleteMenuItem(int itemId) {
        String sql = "DELETE FROM menu WHERE id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, itemId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error deleting menu item: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) { }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) { }
        }
    }

    // ----------------- WALLET (BALANCE) -----------------

    /**
     * Loads the wallet balance for the given ownerId from 'wallets' table.
     * 
     * Expected table:
     *  wallets(owner_id VARCHAR PRIMARY KEY, balance DOUBLE)
     */
    public static double loadWalletBalance(String ownerId) {
        String sql = "SELECT balance FROM wallets WHERE owner_id = ?";
        double balance = 0.0;

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, ownerId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                balance = rs.getDouble("balance");
            }
        } catch (SQLException e) {
            System.out.println("Error loading wallet balance: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) { }
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) { }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) { }
        }

        return balance;
    }

    /**
     * Saves (inserts or updates) the wallet balance for the given ownerId.
     */
    public static void saveWalletBalance(Wallet wallet) {
        String sqlInsert = "INSERT INTO wallets (owner_id, balance) VALUES (?, ?)";
        String sqlUpdate = "UPDATE wallets SET balance = ? WHERE owner_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = getConnection();

            // Try update first
            stmt = conn.prepareStatement(sqlUpdate);
            stmt.setDouble(1, wallet.getBalance());
            stmt.setString(2, wallet.getOwnerId());
            int rows = stmt.executeUpdate();
            stmt.close();
            stmt = null;

            if (rows == 0) {
                // No existing row, insert new
                stmt = conn.prepareStatement(sqlInsert);
                stmt.setString(1, wallet.getOwnerId());
                stmt.setDouble(2, wallet.getBalance());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("Error saving wallet balance: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) { }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) { }
        }
    }

    // ----------------- FEEDBACK -----------------

    /**
     * Saves one feedback entry into 'feedback' table.
     * 
     * Example table:
     *  feedback(
     *      feedback_id VARCHAR,
     *      student_id VARCHAR,
     *      category VARCHAR,
     *      rating INT,
     *      comments TEXT
     *  )
     */
    public static void insertFeedback(Feedback feedback) {
        String sql = "INSERT INTO feedback (feedback_id, student_id, category, rating, comments) " +
                     "VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, feedback.getFeedbackId());
            stmt.setString(2, feedback.getStudentId());
            stmt.setString(3, feedback.getCategory().name());
            stmt.setInt(4, feedback.getRating());
            stmt.setString(5, feedback.getComments());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error inserting feedback: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) { }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) { }
        }
    }
}
