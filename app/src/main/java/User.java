package com.hisabkitab.model;

/**
 * User model for Hisab-Kitab.
 */
public class User {
    private long id;
    private String username;
    private String createdAt; // or long timestamp

    public User(long id, String username, String createdAt) {
        this.id = id;
        this.username = username;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
