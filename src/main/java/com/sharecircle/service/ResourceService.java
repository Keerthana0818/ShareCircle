package com.sharecircle.service;

import com.sharecircle.dao.CategoryDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.model.Resource;
import com.sharecircle.util.ValidationUtil;

/**
 * Validates and coordinates creation, editing, availability updates, and removal of listings.
 */
public class ResourceService {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public ActionResult<Resource> createResource(int ownerId, String title, String categoryIdStr, String description,
                                                 String condition, String resourceType, String availability,
                                                 String location, String returnPeriodStr) {
        ActionResult<Resource> validation = buildValidatedResource(
                0, ownerId, title, categoryIdStr, description, condition, resourceType, availability, location, returnPeriodStr);
        if (!validation.isSuccess()) {
            return validation;
        }
        Resource resource = validation.getData();
        resourceDAO.create(resource);
        return ActionResult.ok("Resource listed successfully!", resource);
    }

    public ActionResult<Resource> updateResource(int resourceId, int ownerId, String title, String categoryIdStr,
                                                 String description, String condition, String resourceType,
                                                 String availability, String location, String returnPeriodStr) {
        Resource existing = resourceDAO.findById(resourceId);
        if (existing == null || existing.getOwnerId() != ownerId) {
            return ActionResult.fail("Resource not found or you do not have permission to edit it.");
        }
        if ("RESERVED".equals(existing.getAvailability()) && !"RESERVED".equals(availability)) {
            return ActionResult.fail("Cannot change availability manually while an accepted exchange is pending handover.");
        }

        ActionResult<Resource> validation = buildValidatedResource(
                resourceId, ownerId, title, categoryIdStr, description, condition, resourceType, availability, location, returnPeriodStr);
        if (!validation.isSuccess()) {
            return validation;
        }
        Resource updated = validation.getData();
        boolean ok = resourceDAO.update(updated);
        if (!ok) {
            return ActionResult.fail("Unable to update listing.");
        }
        return ActionResult.ok("Listing updated successfully.", updated);
    }

    public ActionResult<Void> toggleAvailability(int resourceId, int ownerId) {
        Resource existing = resourceDAO.findById(resourceId);
        if (existing == null || existing.getOwnerId() != ownerId) {
            return ActionResult.fail("Listing not found or unauthorized.");
        }
        if ("RESERVED".equals(existing.getAvailability())) {
            return ActionResult.fail("Reserved items are tied to an accepted request and cannot be toggled.");
        }
        String next = "AVAILABLE".equals(existing.getAvailability()) ? "UNAVAILABLE" : "AVAILABLE";
        boolean ok = resourceDAO.toggleAvailability(resourceId, ownerId, next);
        return ok
                ? ActionResult.ok("Listing marked as " + next.toLowerCase() + ".")
                : ActionResult.fail("Could not update listing availability.");
    }

    public ActionResult<Void> deleteResource(int resourceId, int ownerId) {
        Resource existing = resourceDAO.findById(resourceId);
        if (existing == null || existing.getOwnerId() != ownerId) {
            return ActionResult.fail("Listing not found or unauthorized.");
        }
        if ("RESERVED".equals(existing.getAvailability())) {
            return ActionResult.fail("Cannot delete a resource with an active accepted reservation.");
        }
        boolean ok = resourceDAO.softDeleteByOwner(resourceId, ownerId);
        return ok
                ? ActionResult.ok("Listing deleted successfully.")
                : ActionResult.fail("Could not delete listing.");
    }

    private ActionResult<Resource> buildValidatedResource(int resourceId, int ownerId, String title, String categoryIdStr,
                                                          String description, String condition, String resourceType,
                                                          String availability, String location, String returnPeriodStr) {
        if (!ValidationUtil.isWithinLength(title, 3, 140)) {
            return ActionResult.fail("Resource name must be between 3 and 140 characters.");
        }
        Integer categoryId = ValidationUtil.parsePositiveInt(categoryIdStr);
        if (categoryId == null || categoryDAO.findById(categoryId) == null) {
            return ActionResult.fail("Please select a valid category.");
        }
        if (!ValidationUtil.isWithinLength(description, 10, 2000)) {
            return ActionResult.fail("Description must be between 10 and 2000 characters.");
        }
        if (!ValidationUtil.isValidCondition(condition)) {
            return ActionResult.fail("Please choose a valid condition.");
        }
        if (!ValidationUtil.isValidResourceType(resourceType)) {
            return ActionResult.fail("Please select Lending or Donation.");
        }
        String cleanAvailability = ValidationUtil.isBlank(availability) ? "AVAILABLE" : availability.trim();
        if (!ValidationUtil.isValidAvailability(cleanAvailability)) {
            return ActionResult.fail("Invalid availability status.");
        }
        if (!ValidationUtil.isWithinLength(location, 2, 120)) {
            return ActionResult.fail("Location must be between 2 and 120 characters.");
        }

        Integer returnDays = null;
        if ("LENDING".equals(resourceType)) {
            returnDays = ValidationUtil.parseIntInRange(returnPeriodStr, 1, 365);
            if (returnDays == null) {
                return ActionResult.fail("Expected return period (1 to 365 days) is required for lending items.");
            }
        }

        Resource r = new Resource();
        r.setResourceId(resourceId);
        r.setOwnerId(ownerId);
        r.setCategoryId(categoryId);
        r.setTitle(title.trim());
        r.setDescription(description.trim());
        r.setItemCondition(condition);
        r.setResourceType(resourceType);
        r.setAvailability(cleanAvailability);
        r.setLocation(location.trim());
        r.setReturnPeriodDays(returnDays);
        return ActionResult.ok("Valid", r);
    }
}
