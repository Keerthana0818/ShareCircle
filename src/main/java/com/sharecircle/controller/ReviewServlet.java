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
 * Handles post-exchange feedback and trust score updates.
 */
@WebServlet("/reviews/submit")
public class ReviewServlet extends HttpServlet {

    private final TrustService trustService = new TrustService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        Integer exchangeId = ValidationUtil.parsePositiveInt(request.getParameter("exchangeId"));
        String rating = request.getParameter("rating");
        String comment = request.getParameter("comment");
        String returnTo = request.getParameter("returnTo");

        if (exchangeId == null) {
            FlashUtil.setError(request, "Invalid exchange reference.");
        } else {
            ServletHelper.applyFlash(request, trustService.submitReview(exchangeId, currentUser.getUserId(), rating, comment));
        }

        if ("my-resources".equals(returnTo)) {
            response.sendRedirect(request.getContextPath() + "/my-resources");
        } else if ("incoming".equals(returnTo)) {
            response.sendRedirect(request.getContextPath() + "/my-requests?tab=incoming");
        } else {
            response.sendRedirect(request.getContextPath() + "/my-requests");
        }
    }
}
