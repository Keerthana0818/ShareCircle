package com.sharecircle.controller;

import com.sharecircle.model.User;
import com.sharecircle.service.ActionResult;
import com.sharecircle.service.AuthService;
import com.sharecircle.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Handles member and administrator authentication and session creation.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User current = ServletHelper.getCurrentUser(request);
        if (current != null) {
            response.sendRedirect(request.getContextPath() + (current.isAdmin() ? "/admin/dashboard" : "/dashboard"));
            return;
        }
        request.setAttribute("loginMode", "admin".equals(request.getParameter("mode")) ? "admin" : "user");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String loginMode = request.getParameter("loginMode");
        boolean adminOnly = "admin".equalsIgnoreCase(loginMode);

        ActionResult<User> result = authService.authenticate(email, password, adminOnly);
        if (result.isSuccess()) {
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            User user = result.getData();
            session.setAttribute("currentUser", user);
            FlashUtil.setSuccess(request, result.getMessage());

            String target = user.isAdmin() ? "/admin/dashboard" : "/dashboard";
            response.sendRedirect(request.getContextPath() + target);
            return;
        }

        request.setAttribute("flashError", result.getMessage());
        request.setAttribute("formEmail", email);
        request.setAttribute("loginMode", adminOnly ? "admin" : "user");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
}
