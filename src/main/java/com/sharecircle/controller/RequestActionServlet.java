package com.sharecircle.controller;

import com.sharecircle.dao.RequestDAO;
import com.sharecircle.model.User;
import com.sharecircle.service.RequestExchangeService;
import com.sharecircle.util.FlashUtil;
import com.sharecircle.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Handles borrowing/donation requests, owner decisions, handovers, returns, and request views.
 */
@WebServlet(urlPatterns = {
    "/my-requests", "/requests/create", "/requests/cancel",
    "/requests/accept", "/requests/reject",
    "/exchanges/handover", "/exchanges/return"
})
public class RequestActionServlet extends HttpServlet {

    private final RequestDAO requestDAO = new RequestDAO();
    private final RequestExchangeService requestExchangeService = new RequestExchangeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        String viewTab = request.getParameter("tab");
        if (viewTab == null || viewTab.isEmpty()) {
            viewTab = "outgoing";
        }
        request.setAttribute("activeTab", viewTab);
        request.setAttribute("outgoingRequests", requestDAO.findOutgoingForRequester(currentUser.getUserId()));
        request.setAttribute("incomingRequests", requestDAO.findIncomingForOwner(currentUser.getUserId()));
        request.getRequestDispatcher("/myRequests.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        String path = request.getServletPath();
        String returnTo = request.getParameter("returnTo");

        switch (path) {
            case "/requests/create": {
                Integer resourceId = ValidationUtil.parsePositiveInt(request.getParameter("resourceId"));
                if (resourceId == null) {
                    FlashUtil.setError(request, "Invalid resource selected.");
                    response.sendRedirect(request.getContextPath() + "/resources");
                    return;
                }
                String message = request.getParameter("message");
                ServletHelper.applyFlash(request, requestExchangeService.submitRequest(currentUser, resourceId, message));
                response.sendRedirect(request.getContextPath() + "/resource?id=" + resourceId);
                return;
            }
            case "/requests/cancel": {
                Integer requestId = ValidationUtil.parsePositiveInt(request.getParameter("requestId"));
                if (requestId == null) {
                    FlashUtil.setError(request, "Invalid request ID.");
                } else {
                    ServletHelper.applyFlash(request, requestExchangeService.cancelRequest(requestId, currentUser.getUserId()));
                }
                response.sendRedirect(request.getContextPath() + "/my-requests");
                return;
            }
            case "/requests/accept": {
                Integer requestId = ValidationUtil.parsePositiveInt(request.getParameter("requestId"));
                if (requestId == null) {
                    FlashUtil.setError(request, "Invalid request ID.");
                } else {
                    ServletHelper.applyFlash(request, requestExchangeService.acceptRequest(requestId, currentUser.getUserId()));
                }
                redirectOwnerTarget(request, response, returnTo);
                return;
            }
            case "/requests/reject": {
                Integer requestId = ValidationUtil.parsePositiveInt(request.getParameter("requestId"));
                if (requestId == null) {
                    FlashUtil.setError(request, "Invalid request ID.");
                } else {
                    ServletHelper.applyFlash(request, requestExchangeService.rejectRequest(requestId, currentUser.getUserId()));
                }
                redirectOwnerTarget(request, response, returnTo);
                return;
            }
            case "/exchanges/handover": {
                Integer exchangeId = ValidationUtil.parsePositiveInt(request.getParameter("exchangeId"));
                if (exchangeId == null) {
                    FlashUtil.setError(request, "Invalid exchange ID.");
                } else {
                    ServletHelper.applyFlash(request, requestExchangeService.markHandedOver(exchangeId, currentUser.getUserId()));
                }
                redirectOwnerTarget(request, response, returnTo);
                return;
            }
            case "/exchanges/return": {
                Integer exchangeId = ValidationUtil.parsePositiveInt(request.getParameter("exchangeId"));
                if (exchangeId == null) {
                    FlashUtil.setError(request, "Invalid exchange ID.");
                } else {
                    ServletHelper.applyFlash(request, requestExchangeService.markReturned(exchangeId, currentUser.getUserId()));
                }
                redirectOwnerTarget(request, response, returnTo);
                return;
            }
            default:
                response.sendRedirect(request.getContextPath() + "/my-requests");
                break;
        }
    }

    private void redirectOwnerTarget(HttpServletRequest request, HttpServletResponse response, String returnTo)
            throws IOException {
        if ("my-requests".equals(returnTo)) {
            response.sendRedirect(request.getContextPath() + "/my-requests?tab=incoming");
        } else if ("dashboard".equals(returnTo)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/my-resources");
        }
    }
}
