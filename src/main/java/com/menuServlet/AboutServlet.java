package com.menuServlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.atomic.AtomicInteger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * AboutServlet: Renders a metadata/status page for the cafe,
 * displaying context parameters and visitor count metrics from ServletContext.
 */
public class AboutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. Retrieve configurations from ServletContext
        String cafeName = getServletContext().getInitParameter("cafeName");
        String supportEmail = getServletContext().getInitParameter("supportEmail");

        // 2. Retrieve application-wide statistics from ServletContext
        AtomicInteger hitCounter = (AtomicInteger) getServletContext().getAttribute("requestCount");
        int totalHits = (hitCounter != null) ? hitCounter.get() : 0;

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("    <meta charset='UTF-8'>");
        out.println("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("    <title>About - " + cafeName + "</title>");
        out.println("    <link href='https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600&family=Outfit:wght@400;600;700&display=swap' rel='stylesheet'>");
        out.println("    <style>");
        out.println("        :root {");
        out.println("            --bg: #fdfbf7;");
        out.println("            --primary: #7f5539;");
        out.println("            --primary-light: #b08968;");
        out.println("            --primary-dark: #5c3d2e;");
        out.println("            --text: #3f2f25;");
        out.println("            --white: #ffffff;");
        out.println("            --border: rgba(127, 85, 57, 0.15);");
        out.println("            --card-bg: rgba(255, 255, 255, 0.85);");
        out.println("        }");
        out.println("        * { margin: 0; padding: 0; box-sizing: border-box; font-family: 'Inter', sans-serif; }");
        out.println("        body { background: linear-gradient(135deg, #fdfbf7 0%, #eddcd2 100%); color: var(--text); min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 20px; }");
        out.println("        .about-card { background: var(--card-bg); backdrop-filter: blur(12px); -webkit-backdrop-filter: blur(12px); border: 1px solid var(--border); max-width: 550px; width: 100%; border-radius: 24px; padding: 40px; box-shadow: 0 15px 35px rgba(127, 85, 57, 0.08); text-align: center; }");
        out.println("        .logo { font-size: 32px; font-weight: 700; font-family: 'Outfit', sans-serif; color: var(--primary); margin-bottom: 10px; }");
        out.println("        .tagline { color: var(--primary-light); font-size: 15px; margin-bottom: 25px; font-weight: 500; text-transform: uppercase; letter-spacing: 1px; }");
        out.println("        .desc { font-size: 15px; color: #5a4537; line-height: 1.6; margin-bottom: 30px; text-align: justify; }");
        out.println("        .meta-list { display: flex; flex-direction: column; gap: 15px; text-align: left; margin-bottom: 35px; }");
        out.println("        .meta-item { background: white; border: 1px solid rgba(127, 85, 57, 0.08); padding: 15px 20px; border-radius: 14px; display: flex; justify-content: space-between; align-items: center; }");
        out.println("        .meta-label { font-size: 14px; color: #8a7060; font-weight: 500; }");
        out.println("        .meta-value { font-size: 15px; font-weight: 600; color: var(--primary); }");
        out.println("        .btn-back { display: inline-block; background: var(--primary); color: white; text-decoration: none; padding: 12px 30px; border-radius: 25px; font-weight: 600; font-size: 15px; transition: all 0.2s; box-shadow: 0 4px 15px rgba(127, 85, 57, 0.2); }");
        out.println("        .btn-back:hover { background: var(--primary-dark); transform: translateY(-1px); box-shadow: 0 6px 20px rgba(127, 85, 57, 0.3); }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("    <div class='about-card'>");
        out.println("        <div class='logo'>☕ " + cafeName + "</div>");
        out.println("        <div class='tagline'>Management Portal v1.2</div>");
        out.println("        <p class='desc'>Welcome to " + cafeName + "'s unified administrative dashboard. This platform leverages modern Java EE servlet architecture to facilitate menu operations, track kitchen orders, and evaluate sales insights efficiently.</p>");
        out.println("        <div class='meta-list'>");
        out.println("            <div class='meta-item'>");
        out.println("                <span class='meta-label'>Support Helpdesk</span>");
        out.println("                <span class='meta-value'><a href='mailto:" + supportEmail + "' style='color: var(--primary); text-decoration: none;'>" + supportEmail + "</a></span>");
        out.println("            </div>");
        out.println("            <div class='meta-item'>");
        out.println("                <span class='meta-label'>System Request Hits</span>");
        out.println("                <span class='meta-value' style='background: rgba(127, 85, 57, 0.1); padding: 4px 10px; border-radius: 20px; font-size: 13px;'>" + totalHits + " Sessions / Queries</span>");
        out.println("            </div>");
        out.println("            <div class='meta-item'>");
        out.println("                <span class='meta-label'>Database Connection</span>");
        out.println("                <span class='meta-value' style='color: #2a9d8f;'>Active (MySQL)</span>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <a href='view-menu' class='btn-back'>Return to Dashboard</a>");
        out.println("    </div>");
        out.println("</body>");
        out.println("</html>");
    }
}
