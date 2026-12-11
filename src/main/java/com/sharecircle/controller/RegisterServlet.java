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
import java.io.IOException;

/**
 * Handles new member registration with duplicate-email prevention and server-side validation.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletHelper.getCurrentUser(request) != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String phone = request.getParameter("phone");
        String location = request.getParameter("location");
        String community = request.getParameter("community");

        ActionResult<User> result = authService.register(
                fullName, email, password, confirmPassword, phone, location, community);

        if (result.isSuccess()) {
            FlashUtil.setSuccess(request, result.getMessage());
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.setAttribute("flashError", result.getMessage());
        request.setAttribute("formFullName", fullName);
        request.setAttribute("formEmail", email);
        request.setAttribute("formPhone", phone);
        request.setAttribute("formLocation", location);
        request.setAttribute("formCommunity", community);
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
}
