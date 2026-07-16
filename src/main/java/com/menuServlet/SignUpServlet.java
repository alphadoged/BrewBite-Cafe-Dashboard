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

/**
 * Servlet handling user registration for BrewBite.
 */
public class SignUpServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirm_password");

        // 1. Basic validation
        if (username == null || password == null || confirmPassword == null ||
            username.trim().isEmpty() || password.trim().isEmpty()) {
            response.sendRedirect("signup.html?error=empty");
            return;
        }

        if (!password.equals(confirmPassword)) {
            response.sendRedirect("signup.html?error=mismatch");
            return;
        }

        // 2. Load DB configurations
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");

        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass)) {
                
                // 3. Check if username is already taken
                try (PreparedStatement checkStmt = conn.prepareStatement("SELECT id FROM users WHERE username = ?")) {
                    checkStmt.setString(1, username);
                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (rs.next()) {
                            response.sendRedirect("signup.html?error=exists");
                            return;
                        }
                    }
                }

                // 4. Perform User Registration (Insert new row)
                try (PreparedStatement insertStmt = conn.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)")) {
                    insertStmt.setString(1, username);
                    insertStmt.setString(2, password); // Storing plain text for simplicity in dynamic learning system
                    
                    insertStmt.executeUpdate();
                }
            }

            // Redirect back to login page indicating registration success
            response.sendRedirect("index.html?message=registered");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("signup.html?error=db_error");
        }
    }
}
