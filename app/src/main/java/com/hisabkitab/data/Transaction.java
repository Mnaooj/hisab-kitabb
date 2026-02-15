package com.hisabkitab.data;

public class Transaction {
    public long id;
    public double amount;
    public String type;
    public String category;
    public String note;
    public String method;
    public long timestamp;

    public Transaction(long id, double amount, String type, String category, String note, String method, long timestamp) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.note = note;
        this.method = method;
        this.timestamp = timestamp;
    }

    public boolean isIncome() {
        return "INCOME".equals(type);
    }
}
