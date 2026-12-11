package com.sharecircle.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents a borrowing or donation request along with linked exchange state.
 */
public class BorrowRequest {
    private int requestId;
    private int resourceId;
    private int requesterId;
    private String requestType; // BORROW, DONATION
    private String message;
    private String status;      // PENDING, ACCEPTED, REJECTED, COMPLETED, CANCELLED
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined resource & user details
    private String resourceTitle;
    private String resourceType;
    private String resourceAvailability;
    private String resourceLocation;
    private Integer returnPeriodDays;
    private int ownerId;
    private String ownerName;
    private String ownerPhone;
    private String ownerCommunity;

    private String requesterName;
    private String requesterPhone;
    private String requesterLocation;
    private String requesterCommunity;
    private BigDecimal requesterTrustScore;
    private int requesterCompletedExchanges;

    // Exchange info when accepted/completed
    private Integer exchangeId;
    private String exchangeStatus; // AWAITING_HANDOVER, IN_PROGRESS, COMPLETED
    private Timestamp handedOverAt;
    private Timestamp dueDate;
    private Timestamp returnedAt;
    private Timestamp completedAt;
    private boolean reviewedByCurrentUser;

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public int getResourceId() { return resourceId; }
    public void setResourceId(int resourceId) { this.resourceId = resourceId; }

    public int getRequesterId() { return requesterId; }
    public void setRequesterId(int requesterId) { this.requesterId = requesterId; }

    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getResourceTitle() { return resourceTitle; }
    public void setResourceTitle(String resourceTitle) { this.resourceTitle = resourceTitle; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public String getResourceAvailability() { return resourceAvailability; }
    public void setResourceAvailability(String resourceAvailability) { this.resourceAvailability = resourceAvailability; }

    public String getResourceLocation() { return resourceLocation; }
    public void setResourceLocation(String resourceLocation) { this.resourceLocation = resourceLocation; }

    public Integer getReturnPeriodDays() { return returnPeriodDays; }
    public void setReturnPeriodDays(Integer returnPeriodDays) { this.returnPeriodDays = returnPeriodDays; }

    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }

    public String getOwnerCommunity() { return ownerCommunity; }
    public void setOwnerCommunity(String ownerCommunity) { this.ownerCommunity = ownerCommunity; }

    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }

    public String getRequesterPhone() { return requesterPhone; }
    public void setRequesterPhone(String requesterPhone) { this.requesterPhone = requesterPhone; }

    public String getRequesterLocation() { return requesterLocation; }
    public void setRequesterLocation(String requesterLocation) { this.requesterLocation = requesterLocation; }

    public String getRequesterCommunity() { return requesterCommunity; }
    public void setRequesterCommunity(String requesterCommunity) { this.requesterCommunity = requesterCommunity; }

    public BigDecimal getRequesterTrustScore() { return requesterTrustScore; }
    public void setRequesterTrustScore(BigDecimal requesterTrustScore) { this.requesterTrustScore = requesterTrustScore; }

    public int getRequesterCompletedExchanges() { return requesterCompletedExchanges; }
    public void setRequesterCompletedExchanges(int requesterCompletedExchanges) { this.requesterCompletedExchanges = requesterCompletedExchanges; }

    public Integer getExchangeId() { return exchangeId; }
    public void setExchangeId(Integer exchangeId) { this.exchangeId = exchangeId; }

    public String getExchangeStatus() { return exchangeStatus; }
    public void setExchangeStatus(String exchangeStatus) { this.exchangeStatus = exchangeStatus; }

    public Timestamp getHandedOverAt() { return handedOverAt; }
    public void setHandedOverAt(Timestamp handedOverAt) { this.handedOverAt = handedOverAt; }

    public Timestamp getDueDate() { return dueDate; }
    public void setDueDate(Timestamp dueDate) { this.dueDate = dueDate; }

    public Timestamp getReturnedAt() { return returnedAt; }
    public void setReturnedAt(Timestamp returnedAt) { this.returnedAt = returnedAt; }

    public Timestamp getCompletedAt() { return completedAt; }
    public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }

    public boolean isReviewedByCurrentUser() { return reviewedByCurrentUser; }
    public void setReviewedByCurrentUser(boolean reviewedByCurrentUser) { this.reviewedByCurrentUser = reviewedByCurrentUser; }
}
