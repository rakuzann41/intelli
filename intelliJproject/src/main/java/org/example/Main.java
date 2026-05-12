import java.sql.*;

public class Main {

    // ── Connection settings ───────────────────────────────────────────────────
    private static final String URL = "jdbc:postgresql://localhost:5432/Vehicle%20Rental%20System" +
            "?currentSchema=vehiclerental";
    private static final String USER = "postgres";
    private static final String PASSWORD = "12345678";

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            if (conn != null)
                System.out.println("Connected to the database!\n");
            else {
                System.out.println("Connection attempt failed!");
                return;
            }

            deleteCustomerByEmail(conn, "test.customer@gmail.com");
            deleteCustomerByEmail(conn, "updated.customer@gmail.com");

            // ── READ (all) ────────────────────────────────────────────────────
            System.out.println("=== READ (all) ===");
            readAllCustomers(conn);

            // ── READ (single) ─────────────────────────────────────────────────
            System.out.println("\n=== READ (single: 1) ===");
            readCustomerById(conn, 1);

            // ── CREATE ────────────────────────────────────────────────────────
            System.out.println("\n=== CREATE ===");
            addNewCustomer(
                    conn,
                    "Test",
                    "Customer",
                    "test.customer@gmail.com",
                    "+77070000000",
                    "DL-KZ-9999",
                    "Active"
            );

            // ── READ after CREATE ─────────────────────────────────────────────
            System.out.println("\n=== READ (after create) ===");
            readAllCustomers(conn);

            // ── UPDATE ────────────────────────────────────────────────────────
            System.out.println("\n=== UPDATE ===");
            updateCustomer(
                    conn,
                    "test.customer@gmail.com",
                    "updated.customer@gmail.com",
                    "Inactive"
            );

            // ── READ after UPDATE ─────────────────────────────────────────────
            System.out.println("\n=== READ (after update) ===");
            readAllCustomers(conn);

            // ── DELETE ────────────────────────────────────────────────────────
            System.out.println("\n=== DELETE ===");
            deleteCustomerByEmail(conn, "updated.customer@gmail.com");

            // ── READ after DELETE ─────────────────────────────────────────────
            System.out.println("\n=== READ (after delete) ===");
            readAllCustomers(conn);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ── READ (all) ────────────────────────────────────────────────────────────
    /**
     * Reads and prints all customers.
     */
    public static void readAllCustomers(Connection conn) throws SQLException {

        String sql = "SELECT \"customerID\", \"firstName\", \"lastName\", \"email\", " +
                "\"phone\", \"driverLicenseNo\", \"status\" " +
                "FROM \"Customer\" ORDER BY \"customerID\"";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int count = 0;
            while (rs.next()) {
                printCustomer(rs);
                count++;
            }
            System.out.println("Total rows: " + count);
        }
    }

    // ── READ (single) ─────────────────────────────────────────────────────────
    /**
     * Reads and prints one customer by customerID.
     */
    public static void readCustomerById(Connection conn, int customerID) throws SQLException {

        String sql = "SELECT \"customerID\", \"firstName\", \"lastName\", \"email\", " +
                "\"phone\", \"driverLicenseNo\", \"status\" " +
                "FROM \"Customer\" WHERE \"customerID\" = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next())
                    printCustomer(rs);
                else
                    System.out.println("No customer found with ID: " + customerID);
            }
        }
    }

    // ── CREATE ────────────────────────────────────────────────────────────────
    /**
     * Inserts a new customer.
     * customerID is not included because it is SERIAL / auto-generated.
     */
    public static void addNewCustomer(Connection conn,
                                      String firstName,
                                      String lastName,
                                      String email,
                                      String phone,
                                      String driverLicenseNo,
                                      String status) throws SQLException {

        String sql = "INSERT INTO \"Customer\" " +
                "(\"firstName\", \"lastName\", \"email\", \"phone\", \"driverLicenseNo\", \"status\") " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, email);
            pstmt.setString(4, phone);
            pstmt.setString(5, driverLicenseNo);
            pstmt.setString(6, status);

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Inserted " + rowsAffected + " row(s).");
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    /**
     * Updates customer email and status by old email.
     */
    public static void updateCustomer(Connection conn,
                                      String oldEmail,
                                      String newEmail,
                                      String newStatus) throws SQLException {

        String sql = "UPDATE \"Customer\" " +
                "SET \"email\" = ?, \"status\" = ? " +
                "WHERE \"email\" = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newEmail);
            pstmt.setString(2, newStatus);
            pstmt.setString(3, oldEmail);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0)
                System.out.println("Customer updated successfully.");
            else
                System.out.println("No customer found with email: " + oldEmail);
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    /**
     * Deletes customer by email.
     */
    public static void deleteCustomerByEmail(Connection conn,
                                             String email) throws SQLException {

        String sql = "DELETE FROM \"Customer\" WHERE \"email\" = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0)
                System.out.println("Deleted customer with email: " + email);
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    /**
     * Prints one customer row.
     */
    private static void printCustomer(ResultSet rs) throws SQLException {
        System.out.printf(
                "ID: %-5d | Name: %-12s %-12s | Email: %-30s | Phone: %-15s | License: %-12s | Status: %-10s\n",
                rs.getInt("customerID"),
                rs.getString("firstName"),
                rs.getString("lastName"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("driverLicenseNo"),
                rs.getString("status")
        );
    }
}