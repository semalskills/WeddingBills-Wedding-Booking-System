package dao;

import models.*;
import utils.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VendorDAO {

    public VendorDAO() {
        seedSampleData();
    }

    private void seedSampleData() {
        if (getAllVendors().isEmpty()) {
            addVendor(new PhotographyVendor(UUID.randomUUID().toString(), "Everlasting Clicks", "Colombo", 1200.00, "DSLR + Drone"));
            addVendor(new VenueVendor(UUID.randomUUID().toString(), "Grand Crystal Hall", "Kandy", 5000.00, 500));
            addVendor(new CateringVendor(UUID.randomUUID().toString(), "Royal Feasts", "Galle", 850.00, "Authentic Sri Lankan & Western"));
            addVendor(new MusicVendor(UUID.randomUUID().toString(), "Vibe Masters DJ", "Negombo", 400.00, "Full sound system + lighting"));
            addVendor(new DecorationVendor(UUID.randomUUID().toString(), "Floral Dreams", "Colombo", 750.00, "Pastel & White"));
            addVendor(new PhotographyVendor(UUID.randomUUID().toString(), "Lens & Love Studio", "Colombo", 1500.00, "Mirrorless + Drone"));
            addVendor(new VenueVendor(UUID.randomUUID().toString(), "Sapphire Garden Resort", "Gampaha", 7500.00, 800));
        }
    }

    public void addVendor(Vendor vendor) {
        String sql = "INSERT INTO vendors (id, businessName, category, location, basePrice, extraData, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vendor.getId());
            pstmt.setString(2, vendor.getBusinessName());
            pstmt.setString(3, vendor.getCategory());
            pstmt.setString(4, vendor.getLocation());
            pstmt.setDouble(5, vendor.getBasePrice());
            pstmt.setString(6, extractExtraData(vendor));
            pstmt.setString(7, vendor.getStatus());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String extractExtraData(Vendor v) {
        if (v instanceof PhotographyVendor) return ((PhotographyVendor) v).getEquipmentStyle();
        if (v instanceof VenueVendor) return String.valueOf(((VenueVendor) v).getMaxCapacity());
        if (v instanceof CateringVendor) return ((CateringVendor) v).getCuisineType();
        if (v instanceof MusicVendor) return ((MusicVendor) v).getEquipment();
        if (v instanceof DecorationVendor) return ((DecorationVendor) v).getThemeColor();
        return "";
    }

    public List<Vendor> getAllVendors() {
        List<Vendor> vendors = new ArrayList<>();
        String sql = "SELECT * FROM vendors";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vendors.add(mapRowToVendor(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vendors;
    }

    public List<Vendor> getVendorsByCategory(String category) {
        List<Vendor> vendors = new ArrayList<>();
        String sql = "SELECT * FROM vendors WHERE category = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, category);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    vendors.add(mapRowToVendor(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vendors;
    }

    public Vendor getVendorById(String id) {
        String sql = "SELECT * FROM vendors WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToVendor(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateVendor(Vendor vendor) {
        String sql = "UPDATE vendors SET businessName=?, category=?, location=?, basePrice=?, extraData=?, status=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vendor.getBusinessName());
            pstmt.setString(2, vendor.getCategory());
            pstmt.setString(3, vendor.getLocation());
            pstmt.setDouble(4, vendor.getBasePrice());
            pstmt.setString(5, extractExtraData(vendor));
            pstmt.setString(6, vendor.getStatus());
            pstmt.setString(7, vendor.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteVendor(String id) {
        String sql = "DELETE FROM vendors WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Vendor mapRowToVendor(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String name = rs.getString("businessName");
        String cat = rs.getString("category");
        String loc = rs.getString("location");
        double price = rs.getDouble("basePrice");
        String extra = rs.getString("extraData");
        String status = rs.getString("status");

        switch (cat) {
            case "Photography": return new PhotographyVendor(id, name, loc, price, extra, status);
            case "Venue": return new VenueVendor(id, name, loc, price, Integer.parseInt(extra), status);
            case "Catering": return new CateringVendor(id, name, loc, price, extra, status);
            case "Music": return new MusicVendor(id, name, loc, price, extra, status);
            case "Decoration": return new DecorationVendor(id, name, loc, price, extra, status);
            default: return null;
        }
    }
}
