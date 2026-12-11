package com.sharecircle.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents a shareable community resource listed for lending or donation.
 */
public class Resource {
    private int resourceId;
    private int ownerId;
    private int categoryId;
    private String title;
    private String description;
    private String itemCondition;   // NEW, LIKE_NEW, GOOD, FAIR
    private String resourceType;    // LENDING, DONATION
    private String availability;    // AVAILABLE, RESERVED, UNAVAILABLE
    private String location;
    private Integer returnPeriodDays;
    private boolean removed;
    private int viewCount;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined display attributes
    private String categoryName;
    private String categoryIcon;
    private String ownerName;
    private String ownerLocation;
    private String ownerCommunity;
    private BigDecimal ownerTrustScore;
    private int ownerCompletedExchanges;
    private int totalRequests;

    public int getResourceId() { return resourceId; }
    public void setResourceId(int resourceId) { this.resourceId = resourceId; }

    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getItemCondition() { return itemCondition; }
    public void setItemCondition(String itemCondition) { this.itemCondition = itemCondition; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Integer getReturnPeriodDays() { return returnPeriodDays; }
    public void setReturnPeriodDays(Integer returnPeriodDays) { this.returnPeriodDays = returnPeriodDays; }

    public boolean isRemoved() { return removed; }
    public void setRemoved(boolean removed) { this.removed = removed; }

    public int getViewCount() { return viewCount; }
    public void setViewCount(int viewCount) { this.viewCount = viewCount; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getCategoryIcon() { return categoryIcon; }
    public void setCategoryIcon(String categoryIcon) { this.categoryIcon = categoryIcon; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerLocation() { return ownerLocation; }
    public void setOwnerLocation(String ownerLocation) { this.ownerLocation = ownerLocation; }

    public String getOwnerCommunity() { return ownerCommunity; }
    public void setOwnerCommunity(String ownerCommunity) { this.ownerCommunity = ownerCommunity; }

    public BigDecimal getOwnerTrustScore() { return ownerTrustScore; }
    public void setOwnerTrustScore(BigDecimal ownerTrustScore) { this.ownerTrustScore = ownerTrustScore; }

    public int getOwnerCompletedExchanges() { return ownerCompletedExchanges; }
    public void setOwnerCompletedExchanges(int ownerCompletedExchanges) { this.ownerCompletedExchanges = ownerCompletedExchanges; }

    public int getTotalRequests() { return totalRequests; }
    public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }

    public String getConditionLabel() {
        if (itemCondition == null) return "Good";
        switch (itemCondition) {
            case "NEW": return "Brand New";
            case "LIKE_NEW": return "Like New";
            case "FAIR": return "Fair";
            default: return "Good";
        }
    }

    public String getTypeLabel() {
        return "DONATION".equals(resourceType) ? "Donation" : "Lending";
    }

    public boolean isAvailable() {
        return "AVAILABLE".equals(availability) && !removed;
    }
}
