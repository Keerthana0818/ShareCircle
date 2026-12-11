package com.sharecircle.filter;

import com.sharecircle.util.FlashUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * Enforces UTF-8 request/response encoding and moves one-time flash alerts to request scope.
 */
@WebFilter("/*")
public class CharacterEncodingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        if (req instanceof HttpServletRequest) {
            HttpServletRequest httpReq = (HttpServletRequest) req;
            String uri = httpReq.getRequestURI();
            if (!uri.endsWith(".css") && !uri.endsWith(".png") && !uri.endsWith(".svg")) {
                FlashUtil.moveFlashToRequest(httpReq);
            }
        }
        chain.doFilter(req, res);
    }
}
