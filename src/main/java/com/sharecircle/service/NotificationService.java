package com.sharecircle.service;

import com.sharecircle.dao.ExchangeDAO;
import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.dao.UserDAO;
import com.sharecircle.model.Exchange;
import com.sharecircle.util.ValidationUtil;
import java.util.List;

/**
 * Generates return reminders and broadcasts community announcements.
 */
public class NotificationService {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final ExchangeDAO exchangeDAO = new ExchangeDAO();
    private final UserDAO userDAO = new UserDAO();

    /**
     * Checks active loans due within 48 hours or overdue for a user and emits
     * at most one reminder per 24 hours per exchange.
     */
    public void generateReturnRemindersIfNeeded(int userId) {
        List<Exchange> dueSoon = exchangeDAO.findDueSoonForUser(userId);
        for (Exchange ex : dueSoon) {
            String token = "Exchange #" + ex.getExchangeId();
            if (!notificationDAO.hasRecentReminder(userId, token)) {
                String msg = (ex.getRequesterId() == userId)
                        ? "Reminder (" + token + "): Please return \"" + ex.getResourceTitle() + "\" to " + ex.getOwnerName() + " on time."
                        : "Reminder (" + token + "): \"" + ex.getResourceTitle() + "\" borrowed by " + ex.getRequesterName() + " is due for return soon.";
                String link = (ex.getRequesterId() == userId) ? "/my-requests" : "/my-resources";
                notificationDAO.create(userId, "RETURN_REMINDER", "Resource Return Reminder", msg, link);
            }
        }
    }

    public ActionResult<Void> broadcastAnnouncement(String title, String message) {
        if (!ValidationUtil.isWithinLength(title, 4, 140)) {
            return ActionResult.fail("Announcement title must be between 4 and 140 characters.");
        }
        if (!ValidationUtil.isWithinLength(message, 8, 500)) {
            return ActionResult.fail("Announcement message must be between 8 and 500 characters.");
        }
        List<Integer> userIds = userDAO.findAllActiveUserIds();
        for (Integer uid : userIds) {
            notificationDAO.create(uid, "ANNOUNCEMENT", title.trim(), message.trim(), "/resources");
        }
        return ActionResult.ok("Community announcement sent to " + userIds.size() + " active members.");
    }
}
