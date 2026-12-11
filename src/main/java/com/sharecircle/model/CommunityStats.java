package com.sharecircle.model;

/**
 * Platform-wide sharing and sustainability summary metrics.
 */
public class CommunityStats {
    private int totalUsers;
    private int activeUsers;
    private int totalResources;
    private int availableResources;
    private int lendingResources;
    private int donationResources;
    private int totalRequests;
    private int pendingRequests;
    private int completedExchanges;
    private int activeExchanges;
    private int openReports;
    private int fulfillmentRatePercent;

    public int getTotalUsers() { return totalUsers; }
    public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }

    public int getActiveUsers() { return activeUsers; }
    public void setActiveUsers(int activeUsers) { this.activeUsers = activeUsers; }

    public int getTotalResources() { return totalResources; }
    public void setTotalResources(int totalResources) { this.totalResources = totalResources; }

    public int getAvailableResources() { return availableResources; }
    public void setAvailableResources(int availableResources) { this.availableResources = availableResources; }

    public int getLendingResources() { return lendingResources; }
    public void setLendingResources(int lendingResources) { this.lendingResources = lendingResources; }

    public int getDonationResources() { return donationResources; }
    public void setDonationResources(int donationResources) { this.donationResources = donationResources; }

    public int getTotalRequests() { return totalRequests; }
    public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }

    public int getPendingRequests() { return pendingRequests; }
    public void setPendingRequests(int pendingRequests) { this.pendingRequests = pendingRequests; }

    public int getCompletedExchanges() { return completedExchanges; }
    public void setCompletedExchanges(int completedExchanges) { this.completedExchanges = completedExchanges; }

    public int getActiveExchanges() { return activeExchanges; }
    public void setActiveExchanges(int activeExchanges) { this.activeExchanges = activeExchanges; }

    public int getOpenReports() { return openReports; }
    public void setOpenReports(int openReports) { this.openReports = openReports; }

    public int getFulfillmentRatePercent() { return fulfillmentRatePercent; }
    public void setFulfillmentRatePercent(int fulfillmentRatePercent) { this.fulfillmentRatePercent = fulfillmentRatePercent; }
}
