package com.sharecircle.controller;

import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.model.User;
import com.sharecircle.service.ActionResult;
import com.sharecircle.util.FlashUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Shared controller helpers for session user retrieval, flash messages, and nav counts.
 */
public final class ServletHelper {

    private static final NotificationDAO NOTIFICATION_DAO = new NotificationDAO();

    private ServletHelper() {}

    public static User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null ? (User) session.getAttribute("currentUser") : null;
    }

    public static void populateNavNotifications(HttpServletRequest request) {
        if (request.getAttribute("unreadNotificationCount") != null) {
            return;
        }
        User user = getCurrentUser(request);
        if (user != null) {
            request.setAttribute("unreadNotificationCount", NOTIFICATION_DAO.countUnread(user.getUserId()));
        }
    }

    public static void applyFlash(HttpServletRequest request, ActionResult<?> result) {
        if (result.isSuccess()) {
            FlashUtil.setSuccess(request, result.getMessage());
        } else {
            FlashUtil.setError(request, result.getMessage());
        }
    }
}
