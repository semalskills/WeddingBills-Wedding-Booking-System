package dao;

import models.Client;
import utils.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public ClientDAO() {
    }

    public void addClient(Client client) {
        String sql = "INSERT INTO clients (id, email, password, fullName, phone, weddingDate, budget, weddingLocation) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, client.getId());
            pstmt.setString(2, client.getEmail());
            pstmt.setString(3, client.getPassword());
            pstmt.setString(4, client.getFullName());
            pstmt.setString(5, client.getPhone());
            pstmt.setString(6, client.getWeddingDate());
            pstmt.setDouble(7, client.getBudget());
            pstmt.setString(8, client.getWeddingLocation());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                clients.add(mapRowToClient(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clients;
    }

    public Client getClientById(String id) {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToClient(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Client getClientByEmail(String email) {
        String sql = "SELECT * FROM clients WHERE email = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToClient(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean emailExists(String email) {
        return getClientByEmail(email) != null;
    }

    public void updateClient(Client updated) {
        String sql = "UPDATE clients SET email=?, password=?, fullName=?, phone=?, weddingDate=?, budget=?, weddingLocation=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, updated.getEmail());
            pstmt.setString(2, updated.getPassword());
            pstmt.setString(3, updated.getFullName());
            pstmt.setString(4, updated.getPhone());
            pstmt.setString(5, updated.getWeddingDate());
            pstmt.setDouble(6, updated.getBudget());
            pstmt.setString(7, updated.getWeddingLocation());
            pstmt.setString(8, updated.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteClient(String id) {
        String sql = "DELETE FROM clients WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Client mapRowToClient(ResultSet rs) throws SQLException {
        return new Client(
                rs.getString("id"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("fullName"),
                rs.getString("phone"),
                rs.getString("weddingDate"),
                rs.getDouble("budget"),
                rs.getString("weddingLocation")
        );
    }
}
