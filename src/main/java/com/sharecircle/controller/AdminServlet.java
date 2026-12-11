package com.sharecircle.controller;

import com.sharecircle.dao.ExchangeDAO;
import com.sharecircle.dao.ReportDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.dao.UserDAO;
import com.sharecircle.model.User;
import com.sharecircle.service.AdminService;
import com.sharecircle.service.DemandIntelligenceService;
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
 * Serves the Administrator Dashboard and handles user moderation,
 * listing removal, report resolution, and community announcements.
 */
@WebServlet(urlPatterns = {
    "/admin/dashboard", "/admin/users/toggle-status",
    "/admin/resources/remove", "/admin/reports/resolve", "/admin/announcements"
})
public class AdminServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final ExchangeDAO exchangeDAO = new ExchangeDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final DemandIntelligenceService demandService = new DemandIntelligenceService();
    private final AdminService adminService = new AdminService();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String section = request.getParameter("section");
        if (section == null || section.isEmpty()) {
            section = "overview";
        }
        request.setAttribute("activeSection", section);
        request.setAttribute("report", demandService.analyzeDemand());
        request.setAttribute("users", userDAO.findAllUsers());
        request.setAttribute("resources", resourceDAO.findAllForAdmin());
        request.setAttribute("exchanges", exchangeDAO.findAllForAdmin());
        request.setAttribute("reports", reportDAO.findAllReports());
        request.getRequestDispatcher("/adminDashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User admin = ServletHelper.getCurrentUser(request);
        String path = request.getServletPath();
        String section = "overview";

        switch (path) {
            case "/admin/users/toggle-status": {
                section = "users";
                Integer userId = ValidationUtil.parsePositiveInt(request.getParameter("userId"));
                if (userId == null) {
                    FlashUtil.setError(request, "Invalid member ID.");
                } else {
                    ServletHelper.applyFlash(request, adminService.toggleUserStatus(userId, admin.getUserId()));
                }
                break;
            }
            case "/admin/resources/remove": {
                section = "resources";
                Integer resourceId = ValidationUtil.parsePositiveInt(request.getParameter("resourceId"));
                if (resourceId == null) {
                    FlashUtil.setError(request, "Invalid resource ID.");
                } else {
                    ServletHelper.applyFlash(request, adminService.removeListing(resourceId));
                }
                break;
            }
            case "/admin/reports/resolve": {
                section = "reports";
                Integer reportId = ValidationUtil.parsePositiveInt(request.getParameter("reportId"));
                String status = request.getParameter("status");
                String adminNote = request.getParameter("adminNote");
                if (reportId == null) {
                    FlashUtil.setError(request, "Invalid report ID.");
                } else {
                    ServletHelper.applyFlash(request, adminService.resolveReport(reportId, status, adminNote));
                }
                break;
            }
            case "/admin/announcements": {
                section = "overview";
                String title = request.getParameter("title");
                String message = request.getParameter("message");
                ServletHelper.applyFlash(request, notificationService.broadcastAnnouncement(title, message));
                break;
            }
            default:
                break;
        }

        response.sendRedirect(request.getContextPath() + "/admin/dashboard?section=" + section);
    }
}
