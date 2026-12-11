package com.sharecircle.service;

import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.dao.ReportDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.dao.UserDAO;
import com.sharecircle.model.Resource;
import com.sharecircle.model.User;
import com.sharecircle.util.ValidationUtil;

/**
 * Coordinates administrator moderation actions.
 */
public class AdminService {

    private final UserDAO userDAO = new UserDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public ActionResult<Void> toggleUserStatus(int targetUserId, int adminUserId) {
        if (targetUserId == adminUserId) {
            return ActionResult.fail("You cannot suspend your own administrator account.");
        }
        User target = userDAO.findById(targetUserId);
        if (target == null || target.isAdmin()) {
            return ActionResult.fail("Target member not found or cannot be modified.");
        }
        String nextStatus = target.isActive() ? "SUSPENDED" : "ACTIVE";
        boolean ok = userDAO.updateStatus(targetUserId, nextStatus);
        return ok
                ? ActionResult.ok("User " + target.getFullName() + " is now " + nextStatus + ".")
                : ActionResult.fail("Unable to update member status.");
    }

    public ActionResult<Void> removeListing(int resourceId) {
        Resource resource = resourceDAO.findById(resourceId);
        if (resource == null) {
            return ActionResult.fail("Listing not found or already removed.");
        }
        boolean ok = resourceDAO.removeByAdmin(resourceId);
        if (ok) {
            notificationDAO.create(resource.getOwnerId(), "ANNOUNCEMENT",
                    "Listing Removed by Moderator",
                    "Your listing \"" + resource.getTitle() + "\" was removed by an administrator for policy compliance.",
                    "/my-resources");
            return ActionResult.ok("Listing \"" + resource.getTitle() + "\" removed.");
        }
        return ActionResult.fail("Unable to remove listing.");
    }

    public ActionResult<Void> resolveReport(int reportId, String status, String adminNote) {
        if (!"RESOLVED".equals(status) && !"DISMISSED".equals(status)) {
            return ActionResult.fail("Invalid report resolution status.");
        }
        String cleanNote = ValidationUtil.isBlank(adminNote)
                ? ("RESOLVED".equals(status) ? "Action taken by administrator." : "Reviewed and dismissed.")
                : adminNote.trim();
        boolean ok = reportDAO.resolveReport(reportId, status, cleanNote);
        return ok
                ? ActionResult.ok("Report #" + reportId + " marked as " + status + ".")
                : ActionResult.fail("Report not found.");
    }
}
