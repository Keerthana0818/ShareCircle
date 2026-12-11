package com.sharecircle.controller;

import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.dao.UserDAO;
import com.sharecircle.service.DemandIntelligenceService;
import com.sharecircle.util.FlashUtil;
import com.sharecircle.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Handles About Us and Contact community support pages.
 */
@WebServlet(urlPatterns = {"/about", "/contact"})
public class StaticPageServlet extends HttpServlet {

    private final DemandIntelligenceService demandService = new DemandIntelligenceService();
    private final UserDAO userDAO = new UserDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletHelper.populateNavNotifications(request);
        if ("/about".equals(request.getServletPath())) {
            request.setAttribute("stats", demandService.getCommunityStats());
            request.getRequestDispatcher("/about.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/contact.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/contact".equals(request.getServletPath())) {
            response.sendRedirect(request.getContextPath() + "/about");
            return;
        }
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String subject = request.getParameter("subject");
        String message = request.getParameter("message");

        if (!ValidationUtil.isWithinLength(name, 2, 100)
                || !ValidationUtil.isValidEmail(email)
                || !ValidationUtil.isWithinLength(subject, 3, 100)
                || !ValidationUtil.isWithinLength(message, 10, 400)) {
            request.setAttribute("flashError", "Please complete all fields with valid details (message 10-400 chars).");
            request.setAttribute("formName", name);
            request.setAttribute("formEmail", email);
            request.setAttribute("formSubject", subject);
            request.setAttribute("formMessage", message);
            ServletHelper.populateNavNotifications(request);
            request.getRequestDispatcher("/contact.jsp").forward(request, response);
            return;
        }

        List<Integer> adminIds = userDAO.findAdminIds();
        for (Integer adminId : adminIds) {
            notificationDAO.create(
                    adminId,
                    "ANNOUNCEMENT",
                    "Contact Inquiry: " + subject.trim(),
                    name.trim() + " (" + email.trim() + "): " + message.trim(),
                    "/admin/dashboard"
            );
        }
        FlashUtil.setSuccess(request, "Thank you for reaching out! Your message has been sent to ShareCircle coordinators.");
        response.sendRedirect(request.getContextPath() + "/contact");
    }
}
