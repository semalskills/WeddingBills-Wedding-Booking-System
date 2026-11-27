package dao;

import models.*;
import utils.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public ReviewDAO() {
    }

    public void addReview(Review review) {
        String sql = "INSERT INTO reviews (reviewId, clientId, clientName, vendorId, vendorName, rating, comment, date, reviewType) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, review.getReviewId());
            pstmt.setString(2, review.getClientId());
            pstmt.setString(3, review.getClientName());
            pstmt.setString(4, review.getVendorId());
            pstmt.setString(5, review.getVendorName());
            pstmt.setInt(6, review.getRating());
            pstmt.setString(7, review.getComment());
            pstmt.setString(8, review.getReviewDate());
            pstmt.setString(9, review instanceof VerifiedReview ? "Verified" : "Guest");
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Review> getAllReviews() {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                reviews.add(mapRowToReview(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    public List<Review> getReviewsByVendor(String vendorId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE vendorId = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vendorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapRowToReview(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    public List<Review> getReviewsByClient(String clientId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE clientId = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, clientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapRowToReview(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    public double getAverageRatingForVendor(String vendorId) {
        List<Review> reviews = getReviewsByVendor(vendorId);
        if (reviews.isEmpty()) return 0;
        return reviews.stream().mapToInt(Review::getRating).average().orElse(0);
    }

    public void updateReview(String reviewId, String newComment, int newRating) {
        String sql = "UPDATE reviews SET comment=?, rating=? WHERE reviewId=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newComment);
            pstmt.setInt(2, newRating);
            pstmt.setString(3, reviewId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteReview(String reviewId) {
        String sql = "DELETE FROM reviews WHERE reviewId=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reviewId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Review mapRowToReview(ResultSet rs) throws SQLException {
        String type = rs.getString("reviewType");
        if ("Verified".equals(type)) {
            return new VerifiedReview(
                    rs.getString("reviewId"),
                    rs.getString("clientId"),
                    rs.getString("clientName"),
                    rs.getString("vendorId"),
                    rs.getString("vendorName"),
                    rs.getInt("rating"),
                    rs.getString("comment"),
                    rs.getString("date")
            );
        } else {
            return new GuestReview(
                    rs.getString("reviewId"),
                    rs.getString("clientId"),
                    rs.getString("clientName"),
                    rs.getString("vendorId"),
                    rs.getString("vendorName"),
                    rs.getInt("rating"),
                    rs.getString("comment"),
                    rs.getString("date")
            );
        }
    }
}
