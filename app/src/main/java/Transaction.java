package com.hisabkitab.model;

/**
 * Income or expense transaction model.
 */
public class Transaction {
    public static final String TYPE_INCOME = "income";
    public static final String TYPE_EXPENSE = "expense";

    private long id;
    private long userId;
    private String type;   // income | expense
    private double amount;
    private long categoryId;
    private String categoryName; // resolved for display
    private String note;
    private long date;     // timestamp

    public Transaction(long id, long userId, String type, double amount,
                       long categoryId, String note, long date) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.categoryId = categoryId;
        this.note = note;
        this.date = date;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
}
