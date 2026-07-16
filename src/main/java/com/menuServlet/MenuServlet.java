package com.menuServlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet handling insertion of new menu items via JDBC.
 */
public class MenuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. Session Verification
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminUser") == null) {
            response.sendRedirect("index.html?error=unauthorized");
            return;
        }

        // 2. Read Parameters
        String item = request.getParameter("item");
        String priceStr = request.getParameter("price");
        String desc = request.getParameter("desc");

        if (item == null || priceStr == null || item.trim().isEmpty()) {
            response.sendRedirect("view-menu?error=missing_fields");
            return;
        }

        int price;
        try {
            price = Integer.parseInt(priceStr);
        } catch (NumberFormatException e) {
            response.sendRedirect("view-menu?error=invalid_price");
            return;
        }

        // 3. Load DB credentials globally from web.xml context params
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");

        // 4. Execute Insertion using Try-With-Resources (no leaks, thread-safe)
        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement("INSERT INTO menu (Item, price, description) VALUES (?, ?, ?)")) {
                
                pstmt.setString(1, item);
                pstmt.setInt(2, price);
                pstmt.setString(3, desc);
                
                pstmt.executeUpdate();
            }

            // 5. Post-Redirect-Get (PRG) Pattern: Redirect to dashboard to avoid duplicate posts on refresh
            response.sendRedirect("view-menu?success=added");

        } catch (Exception e) {
            e.printStackTrace();
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<html><head><title>Error</title></head><body>");
            response.getWriter().println("<h2 style='color:red;'>Failed to add dish</h2>");
            response.getWriter().println("<p>" + e.getMessage() + "</p>");
            response.getWriter().println("<a href='view-menu'>Back to Dashboard</a>");
            response.getWriter().println("</body></html>");
        }
    }
}
