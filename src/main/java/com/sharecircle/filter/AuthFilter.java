package com.sharecircle.filter;

import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.dao.UserDAO;
import com.sharecircle.model.User;
import com.sharecircle.util.FlashUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Protects authenticated user routes, validates active account status,
 * and keeps unread notification counts synchronized for the navigation bar.
 */
@WebFilter(urlPatterns = {
    "/dashboard", "/resources/add", "/resources/edit", "/resources/delete",
    "/resources/toggle-availability", "/my-resources", "/my-requests",
    "/requests/*", "/exchanges/*", "/reviews/*", "/reports/*",
    "/notifications", "/notifications/*", "/profile", "/profile/*",
    "/insights", "/admin/*"
})
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        User sessionUser = session != null ? (User) session.getAttribute("currentUser") : null;

        if (sessionUser == null) {
            FlashUtil.setError(request, "Please sign in to access that page.");
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User freshUser = userDAO.findById(sessionUser.getUserId());
        if (freshUser == null || !freshUser.isActive()) {
            session.invalidate();
            FlashUtil.setError(request, "Your account is currently suspended or unavailable. Contact an administrator.");
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        session.setAttribute("currentUser", freshUser);
        request.setAttribute("unreadNotificationCount", notificationDAO.countUnread(freshUser.getUserId()));
        chain.doFilter(req, res);
    }
}
