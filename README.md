# BrewBite - Café Menu Management System

![BrewBite Banner](screenshots/banner.png)

[![Java](https://img.shields.io/badge/Java-21-orange?logo=java)](https://www.oracle.com/java/)
[![Servlet](https://img.shields.io/badge/Servlet%20API-4.0-blue?logo=jakarta)](https://tomcat.apache.org/)
[![Database](https://img.shields.io/badge/MySQL-8.0+-blue?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Tomcat](https://img.shields.io/badge/Apache%20Tomcat-9.0-red?logo=apachetomcat)](https://tomcat.apache.org/)

A secure, modern, and beautiful administration dashboard for managing a café menu. Built using **Java Servlets (J2EE)**, **JDBC**, and **MySQL**, featuring full CRUD operations, session-based authentication, price-range search filtering, and modern responsive glassmorphism designs.

---

## 🌟 Key Features

*   **Secure Admin Login**: Protected dashboard via Servlet-managed `HttpSession`. Unauthenticated users are safely redirected to the login portal with visual error warnings.
*   **Menu Dashboard (Read)**: View all menu items in a modern, responsive administrative table styled with custom CSS gradients and hover effects.
*   **Interactive Dish Management (Create & Delete)**:
    *   **Inline Add Form**: Add dishes (Item Name, Price, Description) directly from the dashboard.
    *   **One-Click Delete**: Clean database deletion for outdated or unavailable items.
*   **Search Filter (Price Range)**: Dynamic JDBC queries filtering items in real-time between a minimum and maximum price range.
*   **Robust Session Management**: Secure Logout servlet to cleanly invalidate sessions and prevent back-button access.
*   **Post/Redirect/Get (PRG) Pattern**: Prevents duplicate database submissions on browser refresh.
*   **Clean Database Architecture**: Dynamic credentials and URLs loaded globally via `web.xml` context-parameters.

---

## 📸 Application Preview

Here are some previews of the BrewBite Café Dashboard in action:

| Login Interface | Sign Up Interface |
| :---: | :---: |
| ![Login Page](screenshots/login.png) | ![Sign Up Page](screenshots/signup.png) |

---

## 🛠️ Tech Stack & Design

*   **Backend**: Java EE Servlet API (version 4.0), JDBC.
*   **Database**: MySQL Community Server.
*   **Frontend**: HTML5, Vanilla CSS3 (custom layouts, warm gradient accents, glassmorphic containers).
*   **Fonts**: *Inter* and *Outfit* loaded via Google Fonts.

---

## 💾 Database Setup

Before running the application, set up your MySQL database with the following table schema:

```sql
-- 1. Create the database
CREATE DATABASE IF NOT EXISTS chaiSutta_db;
USE chaiSutta_db;

-- 2. Create the menu table
CREATE TABLE IF NOT EXISTS menu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    Item VARCHAR(100) NOT NULL,
    price INT NOT NULL,
    description TEXT
);

-- 3. (Optional) Seed some initial items
INSERT INTO menu (Item, price, description) VALUES
('Classic Ginger Chai', 30, 'Warm milk tea brewed with fresh grated ginger.'),
('Elaichi Cardamom Tea', 35, 'Fragrant tea infused with freshly ground cardamom.'),
('Espresso Macchiato', 80, 'Freshly pulled espresso shot with a dollop of foam.'),
('Crispy Veg Sandwich', 110, 'Toasted sandwich filled with fresh garden vegetables and house sauce.');
```

---

## 🚀 Setup & Installation (Eclipse / Tomcat)

1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/YOUR_USERNAME/java-servlet-cafe-management.git
    ```
2.  **Import to Eclipse**:
    *   Open Eclipse IDE.
    *   Go to `File` -> `Import...` -> `Existing Projects into Workspace`.
    *   Select this directory and click `Finish`.
3.  **Database Configuration**:
    *   Open [web.xml](src/main/webapp/WEB-INF/web.xml).
    *   Modify the `<context-param>` values to match your local MySQL credentials:
    ```xml
    <context-param>
        <param-name>url</param-name>
        <param-value>jdbc:mysql://localhost:3306/chaiSutta_db</param-value>
    </context-param>
    <context-param>
        <param-name>user</param-name>
        <param-value>YOUR_MYSQL_USERNAME</param-value>
    </context-param>
    <context-param>
        <param-name>pass</param-name>
        <param-value>YOUR_MYSQL_PASSWORD</param-value>
    </context-param>
    ```
4.  **Run the Server**:
    *   Ensure Apache Tomcat v9.0 is configured in Eclipse.
    *   Right-click the project folder -> `Run As` -> `Run on Server`.
    *   Navigate to `http://localhost:8080/Menu/` in your browser.

---

## 🔒 Credentials
*   **Default Username**: `admin1`
*   **Default Password**: `admin123`

---

## 📁 Repository Structure
```text
├── src/
│   └── main/
│       ├── java/
│       │   └── com/menuServlet/
│       │       ├── LogIn.java              # Validates login and creates session
│       │       ├── LogoutServlet.java      # Invalidates session
│       │       ├── MenuServlet.java        # Handles DB inserts (Create)
│       │       ├── ShowMenu.java           # Dashboard viewer with filters (Read)
│       │       └── DeleteMenuServlet.java  # Deletes menu items (Delete)
│       └── webapp/
│           ├── WEB-INF/
│           │   ├── lib/
│           │   │   └── mysql-connector-j-8.3.0.jar
│           │   └── web.xml                 # Central deployment descriptor & DB configuration
│           └── index.html                  # Beautiful admin login page
└── README.md
```
