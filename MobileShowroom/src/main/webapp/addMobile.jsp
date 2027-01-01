<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.util.Inputs" %>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Mobile - TILLU GADGETS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="bg-gradients"></div>

    <nav class="navbar glass-panel" style="border-radius: 0; border-top: none; border-left: none; border-right: none;">
        <div class="nav-brand">TILLU GADGETS 📱</div>
        <div class="nav-links">
            <a href="dashboard.jsp">Dashboard</a>
            <a href="addMobile.jsp">Inventory</a>
            <a href="AccessoriesServlet">Accessories</a>
            <a href="billing.jsp">Billing</a>
            <a href="report.jsp">Reports</a>
            <a href="customers.jsp">Customers</a><form action="LogoutServlet" method="POST" class="nav-logout"><input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>"><button type="submit">Logout</button></form>
        </div>
    </nav>

    <div class="container" style="display: flex; justify-content: center; align-items: center; min-height: 80vh;">
        
        <div class="glass-panel" style="width: 100%; max-width: 500px; padding: 3rem;">
            <h2 style="text-align: center; margin-bottom: 2rem;">Add New Mobile</h2>
            
            <% 
                String error = request.getParameter("error"); 
                if(error != null) {
            %>
                <div class="error-msg"><%= Inputs.escape(error) %></div>
            <% } %>

            <form action="MobileServlet" method="POST">
                <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
                <input type="hidden" name="action" value="add">
                
                <div class="form-group">
                    <input type="text" name="brand" id="brand" placeholder=" " required>
                    <label for="brand">Brand (e.g., Apple, Samsung)</label>
                </div>
                
                <div class="form-group">
                    <input type="text" name="model" id="model" placeholder=" " required>
                    <label for="model">Model Name</label>
                </div>
                
                <div class="form-group">
                    <input type="number" step="0.01" name="price" id="price" placeholder=" " required>
                    <label for="price">Price (INR ₹)</label>
                </div>
                
                <div class="form-group">
                    <input type="number" name="quantity" id="quantity" placeholder=" " required>
                    <label for="quantity">Quantity</label>
                </div>
                
                <div class="form-group">
                    <input type="text" name="image_url" id="image_url" value="logo.png" maxlength="100" required>
                    <label for="image_url">Packaged image filename</label>
                </div>
                
                <button type="submit" class="btn-glow">Add Mobile to Inventory</button>
            </form>
        </div>

    </div>

</body>
</html>
