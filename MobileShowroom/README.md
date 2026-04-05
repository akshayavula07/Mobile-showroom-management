# Mobile Showroom Management System

A professional, full-stack Java Web Application built with Java Servlets, JSP, MySQL, and styled with a modern "Antigravity UI" (glassmorphism, gradients, and animations).

## Features
- **Admin Authentication**: Secure login portal with a high-quality UI.
- **Inventory Management**: Add and maintain mobile stock quantities.
- **Interactive Dashboard**: View stats (Total Mobiles, Total Brands, Real-time Sales calculations) and brand-wise interactive cards showing models, images, and low-stock alerts.
- **Dynamic Customer Billing**: Javascript-powered billing page to select Brand -> Model -> Auto-fill Price -> Auto-calculate Total + GST.
- **PDF Invoice Generation**: Automatically create and download PDF Bills using **iText**.
- **Excel Export**: Export all generated invoices into an `.xlsx` file using **Apache POI**.

---

## 🔹 Required JAR Files

Since this project is configured to run smoothly with VS Code and Tomcat, you can either let Maven handle dependencies automatically via the provided `pom.xml`, or manually copy the following JAR files to your `src/main/webapp/WEB-INF/lib/` (create the `lib` folder if it doesn't exist).

If using standalone, download and include these:
1. `mysql-connector-java-8.0.x.jar` (For MySQL Database)
2. `itextpdf-5.5.13.3.jar` (For PDF Generation)
3. `poi-5.2.3.jar` (For Excel Export)
4. `poi-ooxml-5.2.3.jar` (For Excel Export)
5. `poi-ooxml-lite-5.2.3.jar`
6. `log4j-api-2.x.jar`
7. `log4j-core-2.x.jar`
8. `commons-collections4-4.4.jar`
9. `commons-compress-1.21.jar`
10. `xmlbeans-5.1.1.jar`

*Recommendation: Open the project in VS Code using the **Extension Pack for Java**, which will read the `pom.xml` and download them automatically.*

---

## 🔹 Step-by-Step Setup Instructions

### 1. Database Setup (XAMPP + MySQL)
1. Open **XAMPP Control Panel** and start **Apache** and **MySQL**.
2. Go to `http://localhost/phpmyadmin` in your browser.
3. Import the `database.sql` file provided in the repository root directory.
   - This creates the `mobile_showroom` database, sets up the tables (`users`, `mobiles`, `customers`, `bills`), and inserts all the sample Apple, Samsung, OnePlus, and Realme data.
4. *Note: Ensure your MySQL root password is empty. If you use a password, update it in `src/main/java/com/showroom/util/DBConnection.java`.*

### 2. VS Code Setup
1. Open **VS Code** and open the `MobileShowroom` folder.
2. Install the following VS Code Extensions if you haven't already:
   - **Extension Pack for Java** (Microsoft)
   - **Community Server Connectors** (Red Hat) - To run Apache Tomcat
3. When VS Code finishes importing the Java Project (via Maven), you will see "Java Projects" in the sidebar Explorer.

### 3. Server Setup (Tomcat Deployment)
1. Download **Apache Tomcat 9** (or 10, though javax APIs target Tomcat 9. Change `javax.*` to `jakarta.*` if using Tomcat 10).
2. In VS Code, go to the "Servers" tab in the bottom panel (or through Community Server Connectors extension).
3. Click **Add New Server**, select **Tomcat 9**, and point it to the folder where you extracted Tomcat.
4. Right-click your `MobileShowroom` project in the "Java Projects" explorer and select **Run on Server**.
5. The browser will open at `http://localhost:8080/MobileShowroom/login.jsp`.

### 4. Application Usage
1. Use the Admin Credentials to log in:
   - Username: `admin`
   - Password: `admin123`
2. Enjoy the Antigravity UI! 🚀
