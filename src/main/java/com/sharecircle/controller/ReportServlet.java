package com.sharecircle.controller;

import com.sharecircle.model.User;
import com.sharecircle.service.TrustService;
import com.sharecircle.util.FlashUtil;
import com.sharecircle.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Handles user reports for inappropriate listings or suspicious behavior.
 */
@WebServlet("/reports/submit")
public class ReportServlet extends HttpServlet {

    private final TrustService trustService = new TrustService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        Integer resourceId = ValidationUtil.parsePositiveInt(request.getParameter("resourceId"));
        Integer reportedUserId = ValidationUtil.parsePositiveInt(request.getParameter("reportedUserId"));
        String reason = request.getParameter("reason");
        String details = request.getParameter("details");

        ServletHelper.applyFlash(request,
                trustService.submitReport(currentUser.getUserId(), resourceId, reportedUserId, reason, details));

        if (resourceId != null) {
            response.sendRedirect(request.getContextPath() + "/resource?id=" + resourceId);
        } else if (reportedUserId != null) {
            response.sendRedirect(request.getContextPath() + "/profile?id=" + reportedUserId);
        } else {
            response.sendRedirect(request.getContextPath() + "/resources");
        }
    }
}
