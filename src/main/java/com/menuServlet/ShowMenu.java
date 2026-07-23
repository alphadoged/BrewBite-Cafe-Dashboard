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
import javax.servlet.http.HttpSession;

/**
 * Servlet presenting the BrewBite Admin Dashboard.
 * Integrates: Stats and Order Management inclusion, and CRUD + Order simulation UI.
 */
public class ShowMenu extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. Session Retrieval (Validation is handled centrally by AuthFilter)
        HttpSession session = request.getSession(false);
        String adminUser = (session != null) ? (String) session.getAttribute("adminUser") : "Admin";
        
        // 2. Fetch price filters if submitted
        String minPriceStr = request.getParameter("minPrice");
        String maxPriceStr = request.getParameter("maxPrice");
        
        Integer minPrice = null;
        Integer maxPrice = null;
        
        try {
            if (minPriceStr != null && !minPriceStr.trim().isEmpty()) {
                minPrice = Integer.parseInt(minPriceStr);
            }
            if (maxPriceStr != null && !maxPriceStr.trim().isEmpty()) {
                maxPrice = Integer.parseInt(maxPriceStr);
            }
        } catch (NumberFormatException e) {
            // Silently ignore format issues for dynamic fallback
        }

        // 3. Database Configurations & Cafe Branding from ServletContext parameters
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");
        String cafeName = getServletContext().getInitParameter("cafeName");
        if (cafeName == null) cafeName = "BrewBite Café";

        // Retrieve global traffic count from ServletContext attributes
        java.util.concurrent.atomic.AtomicInteger hitCounter = 
                (java.util.concurrent.atomic.AtomicInteger) getServletContext().getAttribute("requestCount");
        int totalHits = (hitCounter != null) ? hitCounter.get() : 0;

        // Fetch menu list for ordering dropdown
        StringBuilder optionsHtml = new StringBuilder();
        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement("SELECT id, Item, price FROM menu ORDER BY Item")) {
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        optionsHtml.append("<option value='").append(rs.getInt("id")).append("'>")
                                   .append(rs.getString("Item")).append(" (₹").append(rs.getInt("price")).append(")")
                                   .append("</option>");
                    }
                }
            }
        } catch (Exception e) {
            optionsHtml.append("<option value=''>Error loading items</option>");
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // Start HTML Output
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("    <meta charset='UTF-8'>");
        out.println("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("    <title>" + cafeName + " - Admin Dashboard</title>");
        out.println("    <link href='https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600&family=Outfit:wght@400;600;700&display=swap' rel='stylesheet'>");
        
        // Inject Custom Styles
        out.println("    <style>");
        out.println("        :root {");
        out.println("            --bg: #fdfbf7;");
        out.println("            --primary: #7f5539;");
        out.println("            --primary-light: #b08968;");
        out.println("            --primary-dark: #5c3d2e;");
        out.println("            --accent: #ddb892;");
        out.println("            --text: #3f2f25;");
        out.println("            --text-light: #8a7060;");
        out.println("            --white: #ffffff;");
        out.println("            --border: rgba(127, 85, 57, 0.15);");
        out.println("            --card-bg: rgba(255, 255, 255, 0.8);");
        out.println("            --shadow: 0 10px 30px rgba(127, 85, 57, 0.06);");
        out.println("        }");
        out.println("        * { margin: 0; padding: 0; box-sizing: border-box; font-family: 'Inter', sans-serif; }");
        out.println("        body { background: linear-gradient(135deg, #fdfbf7 0%, #eddcd2 100%); color: var(--text); min-height: 100vh; padding: 0 0 40px 0; }");
        
        // Navigation bar
        out.println("        .navbar { background: rgba(255, 255, 255, 0.85); backdrop-filter: blur(10px); -webkit-backdrop-filter: blur(10px); border-bottom: 1px solid var(--border); padding: 15px 40px; display: flex; justify-content: space-between; align-items: center; position: sticky; top: 0; z-index: 100; box-shadow: 0 2px 10px rgba(127, 85, 57, 0.03); }");
        out.println("        .logo { font-size: 24px; font-weight: 700; font-family: 'Outfit', sans-serif; color: var(--primary); display: flex; align-items: center; gap: 6px; }");
        out.println("        .logo-icon { transform: rotate(-10deg); display: inline-block; }");
        out.println("        .admin-meta { display: flex; align-items: center; gap: 20px; font-size: 14px; }");
        out.println("        .admin-name { font-weight: 600; color: var(--primary); background: rgba(127, 85, 57, 0.08); padding: 6px 12px; border-radius: 20px; }");
        out.println("        .btn-logout { color: #e63946; text-decoration: none; font-weight: 600; display: inline-flex; align-items: center; gap: 4px; padding: 6px 14px; border: 1px solid rgba(230, 57, 70, 0.2); border-radius: 20px; transition: all 0.2s; background: rgba(230, 57, 70, 0.02); }");
        out.println("        .btn-logout:hover { background: #e63946; color: white; border-color: #e63946; }");
        
        // Structure
        out.println("        .container { max-width: 1200px; margin: 30px auto; padding: 0 20px; }");
        out.println("        .dashboard-grid { display: grid; grid-template-columns: 1fr; gap: 30px; }");
        out.println("        @media (min-width: 960px) { .dashboard-grid { grid-template-columns: 360px 1fr; } }");
        out.println("        .left-column-wrapper { display: flex; flex-direction: column; gap: 30px; }");
        out.println("        .right-column-wrapper { display: flex; flex-direction: column; gap: 30px; }");
        
        // Cards
        out.println("        .card { background: var(--card-bg); backdrop-filter: blur(10px); -webkit-backdrop-filter: blur(10px); border: 1px solid rgba(255, 255, 255, 0.6); border-radius: 20px; padding: 24px; box-shadow: var(--shadow); }");
        out.println("        .card-title { font-family: 'Outfit', sans-serif; font-size: 18px; font-weight: 600; color: var(--primary-dark); margin-bottom: 20px; border-bottom: 2px solid var(--accent); padding-bottom: 8px; display: flex; align-items: center; gap: 6px; }");
        
        // Form Styles
        out.println("        .form-group { margin-bottom: 16px; }");
        out.println("        .form-group label { display: block; font-size: 12px; font-weight: 600; text-transform: uppercase; color: var(--primary); margin-bottom: 6px; }");
        out.println("        .form-control { width: 100%; padding: 10px 14px; border: 1px solid var(--border); border-radius: 10px; font-size: 14px; background: rgba(255, 255, 255, 0.8); outline: none; transition: border-color 0.2s, box-shadow 0.2s; }");
        out.println("        .form-control:focus { border-color: var(--primary); box-shadow: 0 0 0 3px rgba(127, 85, 57, 0.1); background: white; }");
        out.println("        .btn-submit { width: 100%; padding: 12px; background: var(--primary); color: white; border: none; border-radius: 10px; font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.2s; box-shadow: 0 4px 10px rgba(127, 85, 57, 0.2); }");
        out.println("        .btn-submit:hover { background: var(--primary-dark); transform: translateY(-1px); }");
        
        // Filter inline styles
        out.println("        .filter-row { display: flex; gap: 10px; align-items: flex-end; margin-bottom: 20px; flex-wrap: wrap; }");
        out.println("        .filter-group { flex: 1; min-width: 120px; }");
        out.println("        .filter-buttons { display: flex; gap: 8px; }");
        out.println("        .btn-filter { padding: 10px 20px; background: var(--primary); color: white; border: none; border-radius: 10px; font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.2s; }");
        out.println("        .btn-filter:hover { background: var(--primary-dark); }");
        out.println("        .btn-reset { padding: 10px 20px; background: #fff; color: var(--primary); border: 1px solid var(--border); border-radius: 10px; font-size: 14px; font-weight: 600; cursor: pointer; text-decoration: none; text-align: center; transition: all 0.2s; }");
        out.println("        .btn-reset:hover { background: #fdfbf7; border-color: var(--primary); }");
        
        // Table Styles
        out.println("        .table-responsive { width: 100%; overflow-x: auto; border-radius: 16px; border: 1px solid var(--border); background: rgba(255, 255, 255, 0.6); }");
        out.println("        table { width: 100%; border-collapse: collapse; text-align: left; font-size: 14px; }");
        out.println("        th { background: rgba(127, 85, 57, 0.08); padding: 14px 18px; color: var(--primary-dark); font-weight: 600; text-transform: uppercase; font-size: 11px; letter-spacing: 0.5px; border-bottom: 2px solid var(--border); }");
        out.println("        td { padding: 14px 18px; border-bottom: 1px solid var(--border); color: var(--text); }");
        out.println("        tr:hover { background-color: rgba(255, 255, 255, 0.9); }");
        out.println("        .dish-id { font-weight: 600; color: var(--primary-light); }");
        out.println("        .dish-name { font-weight: 600; color: var(--primary-dark); font-family: 'Outfit', sans-serif; font-size: 15px; }");
        out.println("        .dish-price { font-weight: 700; color: #2a9d8f; }");
        out.println("        .dish-desc { color: var(--text-light); max-width: 250px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }");
        out.println("        .btn-delete { color: #e63946; background: rgba(230, 57, 70, 0.05); border: 1px solid rgba(230, 57, 70, 0.1); border-radius: 8px; padding: 6px 12px; font-size: 12px; font-weight: 600; cursor: pointer; text-decoration: none; transition: all 0.2s; display: inline-block; }");
        out.println("        .btn-delete:hover { background: #e63946; color: white; border-color: #e63946; }");
        out.println("        .btn-edit { color: #2a9d8f; background: rgba(42, 157, 143, 0.05); border: 1px solid rgba(42, 157, 143, 0.15); border-radius: 8px; padding: 6px 12px; font-size: 12px; font-weight: 600; cursor: pointer; text-decoration: none; transition: all 0.2s; display: inline-block; }");
        out.println("        .btn-edit:hover { background: #2a9d8f; color: white; border-color: #2a9d8f; }");
        out.println("        .empty-state { text-align: center; padding: 40px; color: var(--text-light); }");
        
        // Banner Messages
        out.println("        .alert { padding: 12px 18px; border-radius: 12px; font-size: 14px; font-weight: 500; margin-bottom: 24px; animation: slideDown 0.3s ease-out; }");
        out.println("        .alert-success { background: rgba(40, 167, 69, 0.1); border: 1px solid rgba(40, 167, 69, 0.3); color: #28a745; }");
        out.println("        .alert-info { background: rgba(42, 157, 143, 0.1); border: 1px solid rgba(42, 157, 143, 0.3); color: #2a9d8f; }");
        out.println("        .alert-deleted { background: rgba(253, 126, 20, 0.1); border: 1px solid rgba(253, 126, 20, 0.3); color: #fd7e14; }");
        out.println("        @keyframes slideDown { from { transform: translateY(-15px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        
        // Navigation bar
        out.println("    <nav class='navbar'>");
        out.println("        <div class='logo'>");
        out.println("            <span class='logo-icon'>☕</span> " + cafeName);
        out.println("        </div>");
        out.println("        <div class='admin-meta'>");
        out.println("            <span>Logged in: <span class='admin-name'>" + adminUser + "</span></span>");
        out.println("            <a href='logout' class='btn-logout'>Sign Out</a>");
        out.println("        </div>");
        out.println("    </nav>");
        
        out.println("    <div class='container'>");
        
        // Display toast alerts based on status
        String success = request.getParameter("success");
        String error = request.getParameter("error");
        if ("added".equals(success)) {
            out.println("        <div class='alert alert-success'>✔ New dish successfully added to the menu board.</div>");
        } else if ("deleted".equals(success)) {
            out.println("        <div class='alert alert-deleted'>✔ Dish was successfully deleted.</div>");
        } else if ("updated".equals(success)) {
            out.println("        <div class='alert alert-success'>✔ Menu item was successfully updated.</div>");
        } else if ("order_placed".equals(success)) {
            out.println("        <div class='alert alert-success'>✔ Simulated order placed successfully! Check active orders below.</div>");
        } else if ("order_updated".equals(success)) {
            out.println("        <div class='alert alert-info'>✔ Kitchen orders queue updated successfully.</div>");
        }
        
        if ("not_found".equals(error)) {
            out.println("        <div class='alert alert-deleted'>❌ Item not found.</div>");
        } else if ("db_error".equals(error)) {
            out.println("        <div class='alert alert-deleted'>❌ Database transaction error occurred.</div>");
        }
        
        out.println("        <div class='dashboard-grid'>");
        
        // Left Column: Stats card & Add Dish Card & Simulated order placement
        out.println("            <div class='left-column-wrapper'>");
        
        // Include Stats widget via RequestDispatcher
        request.getRequestDispatcher("/stats").include(request, response);
        
        // Add Dish card
        out.println("                <div class='card'>");
        out.println("                    <h2 class='card-title'><span>🍳</span> Add New Dish</h2>");
        out.println("                    <form action='insert-menu' method='post'>");
        out.println("                        <div class='form-group'>");
        out.println("                            <label for='item'>Dish Name</label>");
        out.println("                            <input type='text' id='item' name='item' class='form-control' placeholder='e.g. Ginger Chai' required>");
        out.println("                        </div>");
        out.println("                        <div class='form-group'>");
        out.println("                            <label for='price'>Price (₹)</label>");
        out.println("                            <input type='number' id='price' name='price' class='form-control' placeholder='e.g. 30' min='1' required>");
        out.println("                        </div>");
        out.println("                        <div class='form-group'>");
        out.println("                            <label for='desc'>Description</label>");
        out.println("                            <textarea id='desc' name='desc' class='form-control' rows='4' placeholder='Short description of ingredients/preparation...'></textarea>");
        out.println("                        </div>");
        out.println("                        <button type='submit' class='btn-submit'>Add to Menu</button>");
        out.println("                    </form>");
        out.println("                </div>");
        
        // Simulate Order Placement Card
        out.println("                <div class='card'>");
        out.println("                    <h2 class='card-title'><span>🛒</span> Simulate Order</h2>");
        out.println("                    <form action='place-order' method='post'>");
        out.println("                        <div class='form-group'>");
        out.println("                            <label for='customerName'>Customer Name</label>");
        out.println("                            <input type='text' id='customerName' name='customerName' class='form-control' placeholder='e.g. John Doe' required>");
        out.println("                        </div>");
        out.println("                        <div class='form-group'>");
        out.println("                            <label for='itemId'>Select Dish</label>");
        out.println("                            <select id='itemId' name='itemId' class='form-control' required>");
        out.println(optionsHtml.toString());
        out.println("                            </select>");
        out.println("                        </div>");
        out.println("                        <div class='form-group'>");
        out.println("                            <label for='quantity'>Quantity</label>");
        out.println("                            <input type='number' id='quantity' name='quantity' class='form-control' value='1' min='1' required>");
        out.println("                        </div>");
        out.println("                        <button type='submit' class='btn-submit' style='background: var(--primary-light);'>Place Simulated Order</button>");
        out.println("                    </form>");
        out.println("                </div>");

        out.println("            </div>"); // End Left Column
        
        // Right Column: Filters, Active menu items list, and Active orders
        out.println("            <div class='right-column-wrapper'>");
        
        // Menu list card
        out.println("                <div class='card'>");
        out.println("                    <h2 class='card-title'><span>📋</span> Active Menu Board</h2>");
        
        // Dynamic Filter Form
        out.println("                    <form action='view-menu' method='get' class='filter-row'>");
        out.println("                        <div class='filter-group'>");
        out.println("                            <label for='minPrice'>Min Price (₹)</label>");
        out.println("                            <input type='number' id='minPrice' name='minPrice' class='form-control' placeholder='Min' value='" + (minPrice != null ? minPrice : "") + "'>");
        out.println("                        </div>");
        out.println("                        <div class='filter-group'>");
        out.println("                            <label for='maxPrice'>Max Price (₹)</label>");
        out.println("                            <input type='number' id='maxPrice' name='maxPrice' class='form-control' placeholder='Max' value='" + (maxPrice != null ? maxPrice : "") + "'>");
        out.println("                        </div>");
        out.println("                        <div class='filter-buttons'>");
        out.println("                            <button type='submit' class='btn-filter'>Filter</button>");
        out.println("                            <a href='view-menu' class='btn-reset'>Reset</a>");
        out.println("                        </div>");
        out.println("                    </form>");
    
        // Execute Database Query for menu items
        String sql = "SELECT * FROM menu";
        boolean filtered = (minPrice != null && maxPrice != null);
        if (filtered) {
            sql += " WHERE price BETWEEN ? AND ?";
        }
        sql += " ORDER BY id DESC";

        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                if (filtered) {
                    pstmt.setInt(1, minPrice);
                    pstmt.setInt(2, maxPrice);
                }

                try (ResultSet rs = pstmt.executeQuery()) {
                    out.println("                    <div class='table-responsive'>");
                    out.println("                        <table>");
                    out.println("                            <thead>");
                    out.println("                                <tr>");
                    out.println("                                    <th style='width: 10%'>ID</th>");
                    out.println("                                    <th style='width: 35%'>Dish Name</th>");
                    out.println("                                    <th style='width: 15%'>Price</th>");
                    out.println("                                    <th style='width: 25%'>Description</th>");
                    out.println("                                    <th style='width: 15%; text-align: center;'>Actions</th>");
                    out.println("                                </tr>");
                    out.println("                            </thead>");
                    out.println("                            <tbody>");

                    boolean hasData = false;
                    while (rs.next()) {
                        hasData = true;
                        int id = rs.getInt("id");
                        String name = rs.getString("Item");
                        int price = rs.getInt("price");
                        String desc = rs.getString("description");
                        if (desc == null) desc = "-";

                        out.println("                                <tr>");
                        out.println("                                    <td class='dish-id'>#" + id + "</td>");
                        out.println("                                    <td class='dish-name'>" + name + "</td>");
                        out.println("                                    <td class='dish-price'>₹" + price + "</td>");
                        out.println("                                    <td class='dish-desc' title='" + desc.replace("'", "&#39;") + "'>" + desc + "</td>");
                        out.println("                                    <td style='text-align: center;'>");
                        out.println("                                        <div style='display: flex; gap: 6px; justify-content: center;'>");
                        out.println("                                            <a href='edit-menu?id=" + id + "' class='btn-edit'>Edit</a>");
                        out.println("                                            <a href='delete-menu?id=" + id + "' class='btn-delete' onclick=\"return confirm('Are you sure you want to delete this item?');\">Delete</a>");
                        out.println("                                        </div>");
                        out.println("                                    </td>");
                        out.println("                                </tr>");
                    }

                    if (!hasData) {
                        out.println("                                <tr>");
                        out.println("                                    <td colspan='5' class='empty-state'>");
                        out.println("                                        🍳 No dishes found. " + (filtered ? "Try resetting the filters." : "Start by adding one on the left!"));
                        out.println("                                    </td>");
                        out.println("                                </tr>");
                    }

                    out.println("                            </tbody>");
                    out.println("                        </table>");
                    out.println("                    </div>");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("                    <div style='color: red; padding: 20px; border: 1px solid rgba(230,57,70,0.2); border-radius:10px; background: rgba(230,57,70,0.05);'>");
            out.println("                        <strong>Database connection error:</strong> " + e.getMessage());
            out.println("                        <p style='margin-top: 10px; font-size: 13px;'>Ensure MySQL service is running. See README.md for instructions.</p>");
            out.println("                    </div>");
        }
        
        out.println("                </div>"); // End active menu card
        
        // Include Kitchen Orders Management section via RequestDispatcher
        request.getRequestDispatcher("/orders").include(request, response);
        
        out.println("            </div>"); // End Right Column
        
        out.println("        </div>"); // End Grid
        
        // Global Footer
        out.println("        <footer style='text-align: center; margin-top: 50px; font-size: 13px; color: #8a7060; border-top: 1px solid rgba(127, 85, 57, 0.1); padding-top: 20px;'>");
        out.println("            ☕ <strong>&copy; 2026 " + cafeName + "</strong> | System Traffic: " + totalHits + " Hits | <a href='about' style='color: #7f5539; text-decoration: none; font-weight: 600;'>About Cafe Details</a>");
        out.println("        </footer>");
        
        out.println("    </div>"); // End Container
        out.println("</body>");
        out.println("</html>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doGet(request, response);
    }
}
