package com.menuServlet;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

/**
 * RequestLoggingFilter: Logs each request's URI and client IP,
 * and maintains a global visitor/request counter in ServletContext.
 */
public class RequestLoggingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        ServletContext context = filterConfig.getServletContext();
        // Initialize the global hit counter if not already set
        if (context.getAttribute("requestCount") == null) {
            context.setAttribute("requestCount", new AtomicInteger(0));
        }
        context.log("RequestLoggingFilter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        ServletContext context = request.getServletContext();

        // Retrieve and increment the hit counter
        AtomicInteger counter = (AtomicInteger) context.getAttribute("requestCount");
        int currentCount = 0;
        if (counter != null) {
            currentCount = counter.incrementAndGet();
        }

        String uri = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        String ipAddress = request.getRemoteAddr();

        // Log request info to servlet log/console
        context.log(String.format("[RequestLoggingFilter] Hit #%d | IP: %s | %s %s", 
                currentCount, ipAddress, method, uri));

        // Pass the request along the filter chain
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup resources if any
    }
}
