package com.example.carrentalcompany.models;

/**
 * User data model
 */
public class User {
    private int id;
    private String email;
    private String fullName;
    private String phone;
    private String role;
    private double walletBalance;
    private String profileImage;
    private boolean isActive;
    private String createdAt;

    public User() {
    }

    public User(int id, String email, String fullName, String phone, String role,
            double walletBalance, String profileImage) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        this.walletBalance = walletBalance;
        this.profileImage = profileImage;
        this.isActive = true;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public double getWalletBalance() {
        return walletBalance;
    }

    public void setWalletBalance(double walletBalance) {
        this.walletBalance = walletBalance;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isCustomer() {
        return "customer".equals(role);
    }

    public boolean isEmployee() {
        return "employee".equals(role);
    }

    public boolean isManager() {
        return "manager".equals(role);
    }
}
