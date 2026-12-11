package com.sharecircle.model;

/**
 * Represents a resource category such as Books, Stationery, Tools, etc.
 */
public class Category {
    private int categoryId;
    private String name;
    private String description;
    private String iconKey;

    public Category() {}

    public Category(int categoryId, String name, String description, String iconKey) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.iconKey = iconKey;
    }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIconKey() { return iconKey; }
    public void setIconKey(String iconKey) { this.iconKey = iconKey; }
}
