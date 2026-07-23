package com.menuServlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * OrderServlet: Handles simulated customer order submissions.
 * Receives menu item, quantity, and customer name, and records it in the database.
 */
public class OrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String itemIdStr = request.getParameter("itemId");
        String quantityStr = request.getParameter("quantity");
        String customerName = request.getParameter("customerName");

        if (itemIdStr == null || quantityStr == null || customerName == null || 
            customerName.trim().isEmpty() || itemIdStr.trim().isEmpty() || quantityStr.trim().isEmpty()) {
            response.sendRedirect("view-menu?error=order_missing_fields");
            return;
        }

        int itemId;
        int quantity;
        try {
            itemId = Integer.parseInt(itemIdStr);
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            response.sendRedirect("view-menu?error=order_invalid_numbers");
            return;
        }

        // Fetch DB credentials globally from web.xml context params
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");

        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement(
                         "INSERT INTO orders (item_id, quantity, customer_name, status) VALUES (?, ?, ?, 'Pending')")) {
                
                pstmt.setInt(1, itemId);
                pstmt.setInt(2, quantity);
                pstmt.setString(3, customerName);
                
                pstmt.executeUpdate();
            }

            response.sendRedirect("view-menu?success=order_placed");

        } catch (Exception e) {
            getServletContext().log("OrderServlet Insertion Error", e);
            response.sendRedirect("view-menu?error=order_db_error");
        }
    }
}
