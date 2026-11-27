package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.File;

public class DatabaseUtil {
    private static final String DB_DIR = System.getProperty("user.home") + "/weddingbliss_data";
    private static final String DB_URL = "jdbc:sqlite:" + DB_DIR + "/weddingbliss.db";

    static {
        try {
            // Ensure directory exists
            File dir = new File(DB_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            // Load driver
            Class.forName("org.sqlite.JDBC");
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Create Clients Table
            stmt.execute("CREATE TABLE IF NOT EXISTS clients (" +
                    "id TEXT PRIMARY KEY, " +
                    "email TEXT UNIQUE, " +
                    "password TEXT, " +
                    "fullName TEXT, " +
                    "phone TEXT, " +
                    "weddingDate TEXT, " +
                    "budget REAL, " +
                    "weddingLocation TEXT)");

            // Create Admins Table
            stmt.execute("CREATE TABLE IF NOT EXISTS admins (" +
                    "id TEXT PRIMARY KEY, " +
                    "email TEXT UNIQUE, " +
                    "password TEXT, " +
                    "fullName TEXT, " +
                    "phone TEXT, " +
                    "role TEXT)");

            // Create Vendors Table
            stmt.execute("CREATE TABLE IF NOT EXISTS vendors (" +
                    "id TEXT PRIMARY KEY, " +
                    "businessName TEXT, " +
                    "category TEXT, " +
                    "location TEXT, " +
                    "basePrice REAL, " +
                    "extraData TEXT, " +
                    "status TEXT)");

            // Create Bookings Table
            stmt.execute("CREATE TABLE IF NOT EXISTS bookings (" +
                    "bookingId TEXT PRIMARY KEY, " +
                    "clientId TEXT, " +
                    "vendorId TEXT, " +
                    "vendorName TEXT, " +
                    "vendorCategory TEXT, " +
                    "eventDate TEXT, " +
                    "bookingDate TEXT, " +
                    "status TEXT, " +
                    "amount REAL, " +
                    "notes TEXT)");

            // Create Payments Table
            stmt.execute("CREATE TABLE IF NOT EXISTS payments (" +
                    "paymentId TEXT PRIMARY KEY, " +
                    "clientId TEXT, " +
                    "vendorId TEXT, " +
                    "vendorName TEXT, " +
                    "description TEXT, " +
                    "amount REAL, " +
                    "paymentType TEXT, " +
                    "status TEXT, " +
                    "paymentDate TEXT)");

            // Create Reviews Table
            stmt.execute("CREATE TABLE IF NOT EXISTS reviews (" +
                    "reviewId TEXT PRIMARY KEY, " +
                    "clientId TEXT, " +
                    "clientName TEXT, " +
                    "vendorId TEXT, " +
                    "vendorName TEXT, " +
                    "rating INTEGER, " +
                    "comment TEXT, " +
                    "date TEXT, " +
                    "reviewType TEXT, " +
                    "extraData TEXT)");

        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
