package com.menuServlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet handling admin login authentication via database query.
 */
public class LogIn extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            response.sendRedirect("index.html?error=invalid");
            return;
        }
        
        // 1. Fetch DB connection parameters from Context parameters
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");

        boolean isValidUser = false;

        // 2. Perform Database-backed authentication (try-with-resources for safety)
        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?")) {
                
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        isValidUser = true; // Record found matches credentials
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback redirect with error indicating system issue
            response.sendRedirect("index.html?error=db_error");
            return;
        }

        // 3. Process Authentication Result
        if (isValidUser) {
            // Create session (sets cookie in browser)
            HttpSession session = request.getSession(true);
            session.setAttribute("adminUser", username);
            
            // Redirect to admin dashboard
            response.sendRedirect("view-menu");
        } else {
            // Redirect back with error code
            response.sendRedirect("index.html?error=invalid");
        }
    }
}
