package dao;

import models.Admin;
import utils.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AdminDAO {

    public AdminDAO() {
        seedDefaultAdmin();
    }

    private void seedDefaultAdmin() {
        if (getAllAdmins().isEmpty()) {
            addAdmin(new Admin(UUID.randomUUID().toString(), "admin@weddingbliss.com", "admin123", "Super Admin", "0000000000", "Super Admin"));
        }
    }

    public void addAdmin(Admin admin) {
        String sql = "INSERT INTO admins (id, email, password, fullName, phone, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, admin.getId());
            pstmt.setString(2, admin.getEmail());
            pstmt.setString(3, admin.getPassword());
            pstmt.setString(4, admin.getFullName());
            pstmt.setString(5, admin.getPhone());
            pstmt.setString(6, admin.getAdminLevel());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        String sql = "SELECT * FROM admins";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                admins.add(mapRowToAdmin(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return admins;
    }

    public Admin getAdminByEmail(String email) {
        String sql = "SELECT * FROM admins WHERE email = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAdmin(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Admin validateLogin(String email, String password) {
        Admin admin = getAdminByEmail(email);
        if (admin != null && admin.getPassword().equals(password)) {
            return admin;
        }
        return null;
    }

    private Admin mapRowToAdmin(ResultSet rs) throws SQLException {
        return new Admin(
                rs.getString("id"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("fullName"),
                rs.getString("phone"),
                rs.getString("role")
        );
    }
}
