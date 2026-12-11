package com.sharecircle.controller;

import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.dao.ReviewDAO;
import com.sharecircle.dao.UserDAO;
import com.sharecircle.model.User;
import com.sharecircle.service.ActionResult;
import com.sharecircle.service.AuthService;
import com.sharecircle.util.FlashUtil;
import com.sharecircle.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Displays member profiles (own editable view or public trust/reviews view) and saves profile edits.
 */
@WebServlet(urlPatterns = {"/profile", "/profile/update", "/profile/password"})
public class ProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        Integer targetId = ValidationUtil.parsePositiveInt(request.getParameter("id"));

        User profileUser = (targetId != null) ? userDAO.findById(targetId) : currentUser;
        if (profileUser == null) {
            FlashUtil.setError(request, "Member profile not found.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        boolean isOwnProfile = profileUser.getUserId() == currentUser.getUserId();
        request.setAttribute("profileUser", profileUser);
        request.setAttribute("isOwnProfile", isOwnProfile);
        request.setAttribute("reviews", reviewDAO.findForReviewee(profileUser.getUserId()));
        request.setAttribute("memberListings", resourceDAO.findByOwner(profileUser.getUserId()));
        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        String path = request.getServletPath();

        if ("/profile/update".equals(path)) {
            ActionResult<User> result = authService.updateProfile(
                    currentUser,
                    request.getParameter("fullName"),
                    request.getParameter("phone"),
                    request.getParameter("location"),
                    request.getParameter("community")
            );
            if (result.isSuccess()) {
                request.getSession().setAttribute("currentUser", result.getData());
            }
            ServletHelper.applyFlash(request, result);
        } else if ("/profile/password".equals(path)) {
            ActionResult<Void> result = authService.changePassword(
                    currentUser,
                    request.getParameter("currentPassword"),
                    request.getParameter("newPassword"),
                    request.getParameter("confirmPassword")
            );
            ServletHelper.applyFlash(request, result);
        }

        response.sendRedirect(request.getContextPath() + "/profile");
    }
}
