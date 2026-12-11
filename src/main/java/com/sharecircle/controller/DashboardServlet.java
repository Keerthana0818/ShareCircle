package com.sharecircle.controller;

import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.dao.RequestDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.model.User;
import com.sharecircle.service.NotificationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Loads the authenticated member's dashboard metrics, pending requests,
 * recently viewed items, and notifications.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationService notificationService = new NotificationService();

    @Override
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletHelper.getCurrentUser(request);
        notificationService.generateReturnRemindersIfNeeded(user.getUserId());

        request.setAttribute("listedCount", resourceDAO.countByOwner(user.getUserId()));
        request.setAttribute("activeRequestCount", requestDAO.countActiveOutgoing(user.getUserId()));
        request.setAttribute("pendingIncomingCount", requestDAO.countPendingIncoming(user.getUserId()));
        request.setAttribute("pendingIncomingRequests", requestDAO.findPendingIncomingForOwner(user.getUserId()));
        request.setAttribute("outgoingRequests", requestDAO.findOutgoingForRequester(user.getUserId()));
        request.setAttribute("recentNotifications", notificationDAO.findByUser(user.getUserId(), 5));
        request.setAttribute("unreadNotificationCount", notificationDAO.countUnread(user.getUserId()));

        HttpSession session = request.getSession(false);
        List<Integer> recentIds = session != null ? (List<Integer>) session.getAttribute("recentlyViewedIds") : null;
        request.setAttribute("recentlyViewedResources", resourceDAO.findByIdsOrdered(recentIds));

        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}
