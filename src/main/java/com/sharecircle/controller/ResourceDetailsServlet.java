package com.sharecircle.controller;

import com.sharecircle.dao.RequestDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.dao.ReviewDAO;
import com.sharecircle.model.Resource;
import com.sharecircle.model.User;
import com.sharecircle.util.FlashUtil;
import com.sharecircle.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedList;

/**
 * Displays detailed resource information, owner trust summary, and tracks recently viewed resources.
 */
@WebServlet("/resource")
public class ResourceDetailsServlet extends HttpServlet {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletHelper.populateNavNotifications(request);

        Integer resourceId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (resourceId == null) {
            FlashUtil.setError(request, "Invalid resource ID.");
            response.sendRedirect(request.getContextPath() + "/resources");
            return;
        }

        Resource resource = resourceDAO.findById(resourceId);
        if (resource == null) {
            FlashUtil.setError(request, "Resource not found or has been removed.");
            response.sendRedirect(request.getContextPath() + "/resources");
            return;
        }

        resourceDAO.incrementViewCount(resourceId);
        resource.setViewCount(resource.getViewCount() + 1);

        // Track up to 5 recently viewed resource IDs in session
        HttpSession session = request.getSession(true);
        LinkedList<Integer> recent = (LinkedList<Integer>) session.getAttribute("recentlyViewedIds");
        if (recent == null) {
            recent = new LinkedList<>();
        }
        recent.remove(resourceId);
        recent.addFirst(resourceId);
        while (recent.size() > 5) {
            recent.removeLast();
        }
        session.setAttribute("recentlyViewedIds", recent);

        User currentUser = ServletHelper.getCurrentUser(request);
        boolean alreadyRequested = currentUser != null && requestDAO.hasActiveRequest(resourceId, currentUser.getUserId());

        request.setAttribute("resource", resource);
        request.setAttribute("alreadyRequested", alreadyRequested);
        request.setAttribute("ownerReviews", reviewDAO.findForReviewee(resource.getOwnerId()));
        request.getRequestDispatcher("/resourceDetails.jsp").forward(request, response);
    }
}
