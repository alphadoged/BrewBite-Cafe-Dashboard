package com.menuServlet;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * AuthFilter: Intercepts secure admin routes to verify session.
 * If unauthorized, uses RequestDispatcher to forward the request to the login page.
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Check if an active session contains the administrator's username
        HttpSession session = httpRequest.getSession(false);
        boolean loggedIn = (session != null && session.getAttribute("adminUser") != null);

        if (loggedIn) {
            // User is authorized, proceed along the filter chain
            chain.doFilter(request, response);
        } else {
            // User is unauthorized. Use RequestDispatcher to forward back to the login page with an error.
            // Note: Forwarding retains the URL but serves the login view.
            RequestDispatcher dispatcher = httpRequest.getRequestDispatcher("index.html?error=unauthorized");
            dispatcher.forward(request, response);
        }
    }

    @Override
    public void destroy() {
        // Cleanup resources if any
    }
}
