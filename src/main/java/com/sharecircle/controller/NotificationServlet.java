package com.sharecircle.controller;

import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.model.User;
import com.sharecircle.service.NotificationService;
import com.sharecircle.util.FlashUtil;
import com.sharecircle.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Displays member notifications and handles marking notifications as read.
 */
@WebServlet(urlPatterns = {"/notifications", "/notifications/read", "/notifications/read-all"})
public class NotificationServlet extends HttpServlet {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        notificationService.generateReturnRemindersIfNeeded(currentUser.getUserId());

        request.setAttribute("notifications", notificationDAO.findByUser(currentUser.getUserId(), 50));
        request.setAttribute("unreadNotificationCount", notificationDAO.countUnread(currentUser.getUserId()));
        request.getRequestDispatcher("/notifications.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        String path = request.getServletPath();

        if ("/notifications/read-all".equals(path)) {
            notificationDAO.markAllAsRead(currentUser.getUserId());
            FlashUtil.setSuccess(request, "All notifications marked as read.");
        } else if ("/notifications/read".equals(path)) {
            Integer id = ValidationUtil.parsePositiveInt(request.getParameter("notificationId"));
            if (id != null && notificationDAO.markAsRead(id, currentUser.getUserId())) {
                FlashUtil.setSuccess(request, "Notification marked as read.");
            }
        }
        response.sendRedirect(request.getContextPath() + "/notifications");
    }
}
