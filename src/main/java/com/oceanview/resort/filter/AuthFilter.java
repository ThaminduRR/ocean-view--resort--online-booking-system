package com.oceanview.resort.filter;

import com.oceanview.resort.util.SessionUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Authentication Filter
 * Protects secured pages by checking if user is logged in
 *
 * FILTER: Intercepts requests to authenticated pages
 * Implements security through session validation
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    // Public paths that don't require authentication
    private static final String[] PUBLIC_PATHS = {
        "/login",
        "/index.html",
        "/index.jsp",
        "/assets/",
        "/css/",
        "/js/",
        "/images/",
        "/favicon.ico"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Filter initialization
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        // Check if path is public
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Check if user is logged in
        if (!SessionUtil.isLoggedIn(req)) {
            // Save original URL for redirect after login
            HttpSession session = req.getSession(true);
            session.setAttribute("originalUrl", uri);

            // Redirect to login
            res.sendRedirect(contextPath + "/login");
            return;
        }

        // Update last activity
        SessionUtil.updateLastActivity(req);

        // User is authenticated, continue
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Filter cleanup
    }

    /**
     * Check if the given path is public (doesn't require authentication)
     */
    private boolean isPublicPath(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.equals(publicPath) || path.startsWith(publicPath)) {
                return true;
            }
        }
        return false;
    }
}
