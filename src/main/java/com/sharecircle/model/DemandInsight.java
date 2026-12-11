package com.sharecircle.model;

/**
 * Aggregated metric row used by Community Demand Intelligence.
 */
public class DemandInsight {
    private int id;
    private String label;
    private String categoryName;
    private String resourceType;
    private int requestCount;
    private int pendingCount;
    private int availableCount;
    private int totalSupplyCount;
    private int completedCount;
    private int shortageGap;
    private int barPercentage;
    private String insightNote;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public int getRequestCount() { return requestCount; }
    public void setRequestCount(int requestCount) { this.requestCount = requestCount; }

    public int getPendingCount() { return pendingCount; }
    public void setPendingCount(int pendingCount) { this.pendingCount = pendingCount; }

    public int getAvailableCount() { return availableCount; }
    public void setAvailableCount(int availableCount) { this.availableCount = availableCount; }

    public int getTotalSupplyCount() { return totalSupplyCount; }
    public void setTotalSupplyCount(int totalSupplyCount) { this.totalSupplyCount = totalSupplyCount; }

    public int getCompletedCount() { return completedCount; }
    public void setCompletedCount(int completedCount) { this.completedCount = completedCount; }

    public int getShortageGap() { return shortageGap; }
    public void setShortageGap(int shortageGap) { this.shortageGap = shortageGap; }

    public int getBarPercentage() { return barPercentage; }
    public void setBarPercentage(int barPercentage) { this.barPercentage = barPercentage; }

    public String getInsightNote() { return insightNote; }
    public void setInsightNote(String insightNote) { this.insightNote = insightNote; }
}
