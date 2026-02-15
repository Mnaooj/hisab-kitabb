package com.hisabkitab.model;

/**
 * Category model (Food, Transport, Bills, Shopping, Others).
 */
public class Category {
    private long id;
    private String name;
    private String icon;

    public Category(long id, String name, String icon) {
        this.id = id;
        this.name = name;
        this.icon = icon != null ? icon : "";
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
