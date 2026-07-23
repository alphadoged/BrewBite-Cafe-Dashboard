# BrewBite - Café Menu & Order Management System

![BrewBite Banner](screenshots/banner.png)

[![Java](https://img.shields.io/badge/Java-21-orange?logo=java)](https://www.oracle.com/java/)
[![Servlet](https://img.shields.io/badge/Servlet%20API-4.0-blue?logo=jakarta)](https://tomcat.apache.org/)
[![Database](https://img.shields.io/badge/MySQL-8.0+-blue?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Tomcat](https://img.shields.io/badge/Apache%20Tomcat-9.0-red?logo=apachetomcat)](https://tomcat.apache.org/)

A secure, modern, and beautiful administration dashboard for managing a café menu and processing kitchen orders. Built using **Java Servlets (J2EE)**, **JDBC**, and **MySQL**, featuring a full CRUD lifecycle, J2EE Filters for authentication and traffic logging, modular servlet inclusions via `RequestDispatcher`, application-wide parameters, and modern responsive glassmorphism designs.

---

## 🌟 Key Features

*   **Centralized Security Filter**: Secured dashboard and administrative routes via a global servlet `Filter`. Unauthenticated requests are automatically intercepted and forwarded to the login screen with warning flags.
*   **Menu Dashboard (Read)**: Displays all menu items in a responsive grid, styled with custom CSS gradients and subtle hover transitions.
*   **Menu Management (Create, Update & Delete)**:
    *   **Inline Add Form**: Add dishes (Item Name, Price, Description) directly from the panel.
    *   **Interactive Edit Form**: Edit existing menu item details on a pre-populated form card.
    *   **One-Click Delete**: Clean, cascaded database deletions for discontinued menu selections.
*   **Real-time Menu Insights**: Side-panel statistics widget displaying total item count, average menu price, and premium items dynamically calculated from the database.
*   **Kitchen Order Simulator & Management**:
    *   **Place simulated orders**: Create active customer orders with custom quantities.
    *   **Active orders list**: Displays incoming orders with real-time status badges (`PENDING` / `COMPLETED`).
    *   **Process orders**: Mark orders as completed or cancel/delete them from the database queue.
*   **Branding & Traffic Metrics**: Displays custom café branding loaded dynamically from context parameters, alongside a global traffic counter tracking all system hits.
*   **Price Filter**: Dynamic JDBC query filtering items in real-time between minimum and maximum prices.
*   **Post/Redirect/Get (PRG) Pattern**: Prevents duplicate database submissions on browser refreshes.

---

## 📸 Application Preview

Here are some previews of the BrewBite Café Dashboard in action:

| Login Interface | Sign Up Interface |
| :---: | :---: |
| ![Login Page](screenshots/login.png) | ![Sign Up Page](screenshots/signup.png) |

---

## 🛠️ J2EE Core Concepts Utilized

1.  **`Filter` (Servlet Filter)**:
    *   `AuthFilter`: Centralizes session checks. Intercepts secure routes and forwards unauthorized users.
    *   `RequestLoggingFilter`: Intercepts all traffic, logs request details to the server console, and updates a global counter.
2.  **`ServletContext`**:
    *   Used to read global application-wide configuration parameters.
    *   Utilized as an application-scope state container to track the global visitor hit counter (`requestCount`) across all sessions.
3.  **`context-param`**:
    *   Defined globally in `web.xml` for centralizing database connection details (`Driver`, `url`, `user`, `pass`) and cafe specifications (`cafeName`, `supportEmail`).
4.  **`RequestDispatcher`**:
    *   `forward()`: Used in filters to route unauthorized requests to the login page.
    *   `include()`: Used in `ShowMenu` to embed outputs from the statistics engine (`/stats`) and the active orders queue (`/orders`) inside a single, modular dashboard layout.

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

-- 3. Create the orders table
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    quantity INT DEFAULT 1,
    customer_name VARCHAR(100) NOT NULL,
    order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) DEFAULT 'Pending',
    FOREIGN KEY (item_id) REFERENCES menu(id) ON DELETE CASCADE
);

-- 4. Seed some initial items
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
    *   Navigate to `http://localhost:8081/Menu/` in your browser. (Note: Port configuration may vary. If Tomcat is configured for port 8081, use `http://localhost:8081/Menu/`).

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
│       │       ├── AuthFilter.java             # Enforces login status on secure endpoints (Filter)
│       │       ├── RequestLoggingFilter.java   # Global hit logging and counter engine (Filter)
│       │       ├── LogIn.java                  # Validates login and creates session
│       │       ├── SignUpServlet.java          # Handles user signup and db registration
│       │       ├── LogoutServlet.java          # Invalidate sessions cleanly
│       │       ├── ShowMenu.java               # Dashboard view controller (Read / Inclusions)
│       │       ├── MenuServlet.java            # Adds menu items (Create)
│       │       ├── EditMenuServlet.java        # Manages menu modifications (Update)
│       │       ├── DeleteMenuServlet.java      # Removes menu items (Delete)
│       │       ├── StatsServlet.java           # Compiles menu database metrics (Read)
│       │       ├── OrderServlet.java           # Receives client orders (Create)
│       │       └── OrderManagementServlet.java # Queue management console (Read / Update / Delete)
│       └── webapp/
│           ├── WEB-INF/
│           │   ├── lib/
│           │   │   └── mysql-connector-j-8.3.0.jar
│           │   └── web.xml                     # Deployment descriptor (Parameters, Filters, Mappings)
│           ├── index.html                      # Glassmorphic admin login page
│           └── signup.html                     # Beautiful admin registration portal
└── README.md
```
