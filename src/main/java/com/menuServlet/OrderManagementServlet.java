package com.menuServlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * OrderManagementServlet: Manages viewing and updating placed customer orders.
 * Designed to be dynamically included inside the main dashboard view.
 */
public class OrderManagementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // 1. Fetch DB connection parameters from Context parameters
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");

        out.println("<div class='orders-card' style='background: rgba(255, 255, 255, 0.8); backdrop-filter: blur(10px); border: 1px solid rgba(127, 85, 57, 0.15); padding: 30px; border-radius: 16px; margin-top: 30px; box-shadow: 0 10px 30px rgba(127, 85, 57, 0.05);'>");
        out.println("    <h3 style='font-family: \"Outfit\", sans-serif; color: #7f5539; margin-bottom: 20px; font-size: 22px; font-weight: 600; display: flex; align-items: center; gap: 8px;'>📋 Active Kitchen Orders</h3>");
        
        out.println("    <div style='overflow-x: auto;'>");
        out.println("        <table style='width: 100%; border-collapse: collapse; text-align: left; font-size: 14px;'>");
        out.println("            <thead>");
        out.println("                <tr style='border-bottom: 2px solid rgba(127, 85, 57, 0.15); color: #7f5539; font-weight: 600;'>");
        out.println("                    <th style='padding: 12px 10px;'>ID</th>");
        out.println("                    <th style='padding: 12px 10px;'>Customer</th>");
        out.println("                    <th style='padding: 12px 10px;'>Item</th>");
        out.println("                    <th style='padding: 12px 10px;'>Quantity</th>");
        out.println("                    <th style='padding: 12px 10px;'>Time</th>");
        out.println("                    <th style='padding: 12px 10px;'>Status</th>");
        out.println("                    <th style='padding: 12px 10px; text-align: right;'>Actions</th>");
        out.println("                </tr>");
        out.println("            </thead>");
        out.println("            <tbody>");

        boolean hasOrders = false;

        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement(
                         "SELECT o.id, o.quantity, o.customer_name, o.order_time, o.status, m.Item " +
                         "FROM orders o JOIN menu m ON o.item_id = m.id " +
                         "ORDER BY o.order_time DESC")) {
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        hasOrders = true;
                        int orderId = rs.getInt("id");
                        String customerName = rs.getString("customer_name");
                        String itemName = rs.getString("Item");
                        int quantity = rs.getInt("quantity");
                        String orderTime = rs.getTimestamp("order_time").toString().substring(11, 16); // HH:mm format
                        String status = rs.getString("status");

                        out.println("<tr style='border-bottom: 1px solid rgba(127, 85, 57, 0.08);'>");
                        out.println("    <td style='padding: 12px 10px; color: #8a7060;'>#" + orderId + "</td>");
                        out.println("    <td style='padding: 12px 10px; font-weight: 600;'>" + customerName + "</td>");
                        out.println("    <td style='padding: 12px 10px;'>" + itemName + "</td>");
                        out.println("    <td style='padding: 12px 10px; font-weight: 600; text-align: center; width: 60px;'>" + quantity + "</td>");
                        out.println("    <td style='padding: 12px 10px; color: #8a7060;'>" + orderTime + "</td>");
                        
                        // Status Badge styling
                        String badgeStyle = "padding: 4px 10px; border-radius: 12px; font-size: 11px; font-weight: 600; text-transform: uppercase;";
                        if ("Pending".equalsIgnoreCase(status)) {
                            badgeStyle += " background: #fef3c7; color: #d97706;";
                        } else {
                            badgeStyle += " background: #d1fae5; color: #059669;";
                        }
                        out.println("    <td style='padding: 12px 10px;'><span style='" + badgeStyle + "'>" + status + "</span></td>");
                        
                        // Actions buttons
                        out.println("    <td style='padding: 12px 10px; text-align: right;'>");
                        out.println("        <div style='display: inline-flex; gap: 8px; justify-content: flex-end;'>");
                        
                        if ("Pending".equalsIgnoreCase(status)) {
                            // Form to mark completed
                            out.println("            <form action='orders' method='POST' style='margin: 0;'>");
                            out.println("                <input type='hidden' name='action' value='complete'>");
                            out.println("                <input type='hidden' name='id' value='" + orderId + "'>");
                            out.println("                <button type='submit' style='background: #2a9d8f; color: white; border: none; padding: 6px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; cursor: pointer; transition: all 0.2s;'>Complete</button>");
                            out.println("            </form>");
                        }
                        
                        // Form to cancel/delete
                        out.println("            <form action='orders' method='POST' style='margin: 0;'>");
                        out.println("                <input type='hidden' name='action' value='delete'>");
                        out.println("                <input type='hidden' name='id' value='" + orderId + "'>");
                        out.println("                <button type='submit' style='background: transparent; border: 1px solid rgba(230, 57, 70, 0.3); color: #e63946; padding: 5px 11px; border-radius: 20px; font-size: 12px; font-weight: 500; cursor: pointer; transition: all 0.2s;'>Delete</button>");
                        out.println("            </form>");
                        
                        out.println("        </div>");
                        out.println("    </td>");
                        out.println("</tr>");
                    }
                }
            }
        } catch (Exception e) {
            getServletContext().log("OrderManagementServlet Database Error", e);
            out.println("<tr><td colspan='7' style='padding: 20px; text-align: center; color: red;'>Database Connection Error. Unable to fetch orders.</td></tr>");
        }

        if (!hasOrders) {
            out.println("<tr><td colspan='7' style='padding: 30px; text-align: center; color: #8a7060; font-style: italic;'>No orders in the queue right now. Simulate an order below!</td></tr>");
        }

        out.println("            </tbody>");
        out.println("        </table>");
        out.println("    </div>");
        out.println("</div>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String idStr = request.getParameter("id");

        if (action == null || idStr == null || idStr.trim().isEmpty()) {
            response.sendRedirect("view-menu");
            return;
        }

        int orderId = Integer.parseInt(idStr);

        // Fetch DB parameters from ServletContext context parameters
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");

        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass)) {
                if ("complete".equalsIgnoreCase(action)) {
                    try (PreparedStatement pstmt = conn.prepareStatement("UPDATE orders SET status = 'Completed' WHERE id = ?")) {
                        pstmt.setInt(1, orderId);
                        pstmt.executeUpdate();
                    }
                } else if ("delete".equalsIgnoreCase(action)) {
                    try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM orders WHERE id = ?")) {
                        pstmt.setInt(1, orderId);
                        pstmt.executeUpdate();
                    }
                }
            }
            
            response.sendRedirect("view-menu?success=order_updated");

        } catch (Exception e) {
            getServletContext().log("OrderManagementServlet Action Error", e);
            response.sendRedirect("view-menu?error=order_action_failed");
        }
    }
}
