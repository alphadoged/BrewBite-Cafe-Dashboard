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
 * Servlet handling secure deletion of menu items via JDBC.
 */
public class DeleteMenuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. Session Verification
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminUser") == null) {
            response.sendRedirect("index.html?error=unauthorized");
            return;
        }

        // 2. Read ID Parameter
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            response.sendRedirect("view-menu");
            return;
        }

        int id = Integer.parseInt(idStr);

        // 3. Retrieve DB credentials globally from web.xml context params
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");

        // 4. JDBC Execution using Try-With-Resources for automatic closing
        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement("DELETE FROM menu WHERE id = ?")) {
                
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
            
            // Redirect back to dashboard indicating success
            response.sendRedirect("view-menu?success=deleted");
            
        } catch (Exception e) {
            e.printStackTrace();
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<html><body>");
            response.getWriter().println("<h2 style='color:red;'>Failed to delete dish</h2>");
            response.getWriter().println("<p>" + e.getMessage() + "</p>");
            response.getWriter().println("<a href='view-menu'>Back to Dashboard</a>");
            response.getWriter().println("</body></html>");
        }
    }
}
