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
 * EditMenuServlet: Manages updating existing menu items.
 * - doGet: Renders a beautiful form prepopulated with current dish details.
 * - doPost: Receives the modifications, updates the DB, and redirects.
 */
public class EditMenuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            response.sendRedirect("view-menu");
            return;
        }

        int id = Integer.parseInt(idStr);

        // Fetch DB connection parameters from Context parameters
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");
        String cafeName = getServletContext().getInitParameter("cafeName");

        String itemName = "";
        int price = 0;
        String desc = "";
        boolean found = false;

        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM menu WHERE id = ?")) {
                
                pstmt.setInt(1, id);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        itemName = rs.getString("Item");
                        price = rs.getInt("price");
                        desc = rs.getString("description");
                        found = true;
                    }
                }
            }
        } catch (Exception e) {
            getServletContext().log("EditMenuServlet Database Error", e);
        }

        if (!found) {
            response.sendRedirect("view-menu?error=not_found");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("    <meta charset='UTF-8'>");
        out.println("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("    <title>Edit Dish - " + cafeName + "</title>");
        out.println("    <link href='https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600&family=Outfit:wght@400;600;700&display=swap' rel='stylesheet'>");
        out.println("    <style>");
        out.println("        :root {");
        out.println("            --bg: #fdfbf7;");
        out.println("            --primary: #7f5539;");
        out.println("            --primary-light: #b08968;");
        out.println("            --primary-dark: #5c3d2e;");
        out.println("            --accent: #ddb892;");
        out.println("            --text: #3f2f25;");
        out.println("            --white: #ffffff;");
        out.println("            --border: rgba(127, 85, 57, 0.15);");
        out.println("            --card-bg: rgba(255, 255, 255, 0.85);");
        out.println("        }");
        out.println("        * { margin: 0; padding: 0; box-sizing: border-box; font-family: 'Inter', sans-serif; }");
        out.println("        body { background: linear-gradient(135deg, #fdfbf7 0%, #eddcd2 100%); color: var(--text); min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 20px; }");
        out.println("        .form-card { background: var(--card-bg); backdrop-filter: blur(10px); border: 1px solid var(--border); max-width: 500px; width: 100%; border-radius: 20px; padding: 35px; box-shadow: 0 12px 30px rgba(127, 85, 57, 0.08); }");
        out.println("        .header { margin-bottom: 25px; text-align: center; }");
        out.println("        .title { font-family: 'Outfit', sans-serif; font-size: 24px; font-weight: 700; color: var(--primary); }");
        out.println("        .subtitle { font-size: 13px; color: #8a7060; margin-top: 5px; }");
        out.println("        .form-group { margin-bottom: 20px; display: flex; flex-direction: column; gap: 6px; }");
        out.println("        label { font-size: 13px; font-weight: 600; color: var(--primary); text-transform: uppercase; letter-spacing: 0.5px; }");
        out.println("        input, textarea { padding: 12px 16px; border: 1px solid var(--border); border-radius: 10px; background: rgba(255, 255, 255, 0.7); color: var(--text); font-size: 14px; outline: none; transition: border-color 0.2s, box-shadow 0.2s; }");
        out.println("        input:focus, textarea:focus { border-color: var(--primary); box-shadow: 0 0 0 3px rgba(127, 85, 57, 0.1); }");
        out.println("        .btn-group { display: flex; gap: 15px; margin-top: 30px; }");
        out.println("        .btn { flex: 1; padding: 12px; border-radius: 25px; font-weight: 600; font-size: 14px; text-align: center; cursor: pointer; text-decoration: none; transition: all 0.2s; }");
        out.println("        .btn-submit { background: var(--primary); color: white; border: none; box-shadow: 0 4px 12px rgba(127, 85, 57, 0.15); }");
        out.println("        .btn-submit:hover { background: var(--primary-dark); }");
        out.println("        .btn-cancel { background: transparent; border: 1px solid var(--border); color: #8a7060; }");
        out.println("        .btn-cancel:hover { background: rgba(127, 85, 57, 0.05); color: var(--primary); }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("    <div class='form-card'>");
        out.println("        <div class='header'>");
        out.println("            <div class='title'>✍️ Edit Menu Item</div>");
        out.println("            <div class='subtitle'>Modify the specifications of your cafe selection</div>");
        out.println("        </div>");
        out.println("        <form action='edit-menu' method='POST'>");
        out.println("            <input type='hidden' name='id' value='" + id + "'>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='item'>Dish / Item Name</label>");
        out.println("                <input type='text' id='item' name='item' value='" + itemName.replace("'", "&#39;") + "' required placeholder='e.g., Cold Brew Coffee'>");
        out.println("            </div>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='price'>Price (₹)</label>");
        out.println("                <input type='number' id='price' name='price' value='" + price + "' required min='1' placeholder='Price in INR'>");
        out.println("            </div>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='desc'>Description</label>");
        out.println("                <textarea id='desc' name='desc' rows='4' placeholder='Describe flavor profiles, ingredients, etc.'>" + (desc != null ? desc : "") + "</textarea>");
        out.println("            </div>");
        
        out.println("            <div class='btn-group'>");
        out.println("                <a href='view-menu' class='btn btn-cancel'>Cancel</a>");
        out.println("                <button type='submit' class='btn btn-submit'>Save Changes</button>");
        out.println("            </div>");
        out.println("        </form>");
        out.println("    </div>");
        out.println("</body>");
        out.println("</html>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String idStr = request.getParameter("id");
        String item = request.getParameter("item");
        String priceStr = request.getParameter("price");
        String desc = request.getParameter("desc");

        if (idStr == null || item == null || priceStr == null || item.trim().isEmpty()) {
            response.sendRedirect("view-menu?error=missing_fields");
            return;
        }

        int id = Integer.parseInt(idStr);
        int price;
        try {
            price = Integer.parseInt(priceStr);
        } catch (NumberFormatException e) {
            response.sendRedirect("view-menu?error=invalid_price");
            return;
        }

        // Fetch DB connection parameters from Context parameters
        String driver = getServletContext().getInitParameter("Driver");
        String url = getServletContext().getInitParameter("url");
        String dbUser = getServletContext().getInitParameter("user");
        String dbPass = getServletContext().getInitParameter("pass");

        try {
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pstmt = conn.prepareStatement("UPDATE menu SET Item = ?, price = ?, description = ? WHERE id = ?")) {
                
                pstmt.setString(1, item);
                pstmt.setInt(2, price);
                pstmt.setString(3, desc);
                pstmt.setInt(4, id);
                
                pstmt.executeUpdate();
            }
            
            response.sendRedirect("view-menu?success=updated");
            
        } catch (Exception e) {
            getServletContext().log("EditMenuServlet Update Error", e);
            response.sendRedirect("view-menu?error=db_error");
        }
    }
}
