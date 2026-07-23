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
 * StatsServlet: Queries database for menu analytics and outputs an HTML card widget.
 * Designed to be dynamically included inside the main dashboard.
 */
public class StatsServlet extends HttpServlet {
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

        int totalDishes = 0;
        double avgPrice = 0.0;
        String expItem = "N/A";
        int expPrice = 0;

        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass)) {
                
                // Query 1: Total Dishes
                try (PreparedStatement pstmt1 = conn.prepareStatement("SELECT COUNT(*) FROM menu");
                     ResultSet rs1 = pstmt1.executeQuery()) {
                    if (rs1.next()) {
                        totalDishes = rs1.getInt(1);
                    }
                }

                // Query 2: Average Price
                try (PreparedStatement pstmt2 = conn.prepareStatement("SELECT AVG(price) FROM menu");
                     ResultSet rs2 = pstmt2.executeQuery()) {
                    if (rs2.next()) {
                        avgPrice = rs2.getDouble(1);
                    }
                }

                // Query 3: Most Expensive Item
                try (PreparedStatement pstmt3 = conn.prepareStatement("SELECT Item, price FROM menu ORDER BY price DESC LIMIT 1");
                     ResultSet rs3 = pstmt3.executeQuery()) {
                    if (rs3.next()) {
                        expItem = rs3.getString("Item");
                        expPrice = rs3.getInt("price");
                    }
                }
            }
        } catch (Exception e) {
            getServletContext().log("StatsServlet Database Error", e);
        }

        // Renders statistics container (Glassmorphic design matching dashboard)
        out.println("<div class='stats-container' style='background: rgba(255, 255, 255, 0.7); backdrop-filter: blur(10px); border: 1px solid rgba(127, 85, 57, 0.15); padding: 25px; border-radius: 16px; margin-bottom: 25px; box-shadow: 0 8px 32px rgba(127, 85, 57, 0.05);'>");
        out.println("    <h3 style='font-family: \"Outfit\", sans-serif; color: #7f5539; margin-bottom: 18px; font-size: 20px; font-weight: 600; border-bottom: 2px solid rgba(127, 85, 57, 0.1); padding-bottom: 8px;'>📊 Menu Insights</h3>");
        out.println("    <div class='stats-grid' style='display: grid; grid-template-columns: 1fr; gap: 15px;'>");
        
        // Stat Card 1
        out.println("        <div style='background: white; border: 1px solid rgba(127, 85, 57, 0.1); padding: 12px 15px; border-radius: 12px; display: flex; justify-content: space-between; align-items: center;'>");
        out.println("            <span style='font-size: 14px; color: #8a7060; font-weight: 500;'>Total Items</span>");
        out.println("            <span style='font-size: 20px; font-weight: 700; color: #7f5539;'>" + totalDishes + "</span>");
        out.println("        </div>");
        
        // Stat Card 2
        out.println("        <div style='background: white; border: 1px solid rgba(127, 85, 57, 0.1); padding: 12px 15px; border-radius: 12px; display: flex; justify-content: space-between; align-items: center;'>");
        out.println("            <span style='font-size: 14px; color: #8a7060; font-weight: 500;'>Average Price</span>");
        out.println("            <span style='font-size: 20px; font-weight: 700; color: #7f5539;'>₹" + String.format("%.2f", avgPrice) + "</span>");
        out.println("        </div>");

        // Stat Card 3
        out.println("        <div style='background: white; border: 1px solid rgba(127, 85, 57, 0.1); padding: 12px 15px; border-radius: 12px; display: flex; flex-direction: column; gap: 4px;'>");
        out.println("            <span style='font-size: 13px; color: #8a7060; font-weight: 500;'>Premium Dish</span>");
        out.println("            <span style='font-size: 15px; font-weight: 600; color: #7f5539; text-overflow: ellipsis; overflow: hidden; white-space: nowrap;'>" + expItem + "</span>");
        out.println("            <span style='font-size: 14px; font-weight: 700; color: #b08968; align-self: flex-end;'>₹" + expPrice + "</span>");
        out.println("        </div>");

        out.println("    </div>");
        out.println("</div>");
    }
}
