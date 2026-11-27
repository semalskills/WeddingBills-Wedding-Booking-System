package dao;

import models.Payment;
import utils.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    public PaymentDAO() {
    }

    public void addPayment(Payment payment) {
        String sql = "INSERT INTO payments (paymentId, clientId, vendorId, vendorName, description, amount, paymentType, status, paymentDate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, payment.getPaymentId());
            pstmt.setString(2, payment.getClientId());
            pstmt.setString(3, payment.getVendorId());
            pstmt.setString(4, payment.getVendorName());
            pstmt.setString(5, payment.getDescription());
            pstmt.setDouble(6, payment.getAmount());
            pstmt.setString(7, payment.getPaymentType());
            pstmt.setString(8, payment.getStatus());
            pstmt.setString(9, payment.getPaymentDate());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                payments.add(mapRowToPayment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }

    public List<Payment> getPaymentsByClient(String clientId) {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE clientId = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, clientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapRowToPayment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }

    public double getTotalPaidByClient(String clientId) {
        return getPaymentsByClient(clientId).stream()
                .filter(p -> "Paid".equals(p.getStatus()))
                .mapToDouble(Payment::getAmount)
                .sum();
    }

    public void updatePaymentStatus(String paymentId, String newStatus) {
        String sql = "UPDATE payments SET status=? WHERE paymentId=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setString(2, paymentId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deletePayment(String paymentId) {
        String sql = "DELETE FROM payments WHERE paymentId=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, paymentId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Payment mapRowToPayment(ResultSet rs) throws SQLException {
        return new Payment(
                rs.getString("paymentId"),
                rs.getString("clientId"),
                rs.getString("vendorId"),
                rs.getString("vendorName"),
                rs.getString("description"),
                rs.getDouble("amount"),
                rs.getString("paymentType"),
                rs.getString("status"),
                rs.getString("paymentDate")
        );
    }
}
