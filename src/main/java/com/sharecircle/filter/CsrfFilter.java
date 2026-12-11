package com.sharecircle.filter;

import com.sharecircle.util.CsrfUtil;
import com.sharecircle.util.FlashUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Issues per-session CSRF tokens on GET requests and validates tokens on POST requests.
 */
@WebFilter("/*")
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String uri = request.getRequestURI();
        if (uri.endsWith(".css") || uri.endsWith(".png") || uri.endsWith(".svg")) {
            chain.doFilter(req, res);
            return;
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            if (!CsrfUtil.isValid(request)) {
                FlashUtil.setError(request, "Security token expired or invalid. Please submit the form again.");
                String referer = request.getHeader("Referer");
                if (referer != null && referer.contains(request.getContextPath())) {
                    response.sendRedirect(referer);
                } else {
                    response.sendRedirect(request.getContextPath() + "/login");
                }
                return;
            }
        } else {
            CsrfUtil.ensureToken(request.getSession(true));
        }

        chain.doFilter(req, res);
    }
}
