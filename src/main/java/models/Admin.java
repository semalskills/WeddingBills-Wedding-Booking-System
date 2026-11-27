package models;

/**
 * Admin model — inherits from User.
 * OOP Concept: Encapsulation, Inheritance from User class.
 * Manages platform operations.
 */
public class Admin extends User {
    private String adminLevel; // e.g., "Super", "Moderator"

    public Admin(String id, String email, String password, String fullName,
                 String phone, String adminLevel) {
        super(id, email, password, fullName, phone);
        this.adminLevel = adminLevel;
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public String toFileString() {
        // Format: id|email|password|fullName|phone|adminLevel
        return getId() + "|" + getEmail() + "|" + getPassword() + "|" +
               getFullName() + "|" + getPhone() + "|" + adminLevel;
    }

    // Getters and Setters - Encapsulation
    public String getAdminLevel() { return adminLevel; }
    public void setAdminLevel(String adminLevel) { this.adminLevel = adminLevel; }
}
