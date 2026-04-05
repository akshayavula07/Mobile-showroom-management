<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.dao.MobileDAO, com.showroom.dao.BillDAO, com.showroom.model.Mobile, com.showroom.model.Bill" %>
<%@ page import="java.util.List" %>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    MobileDAO mobileDAO = new MobileDAO();
    BillDAO billDAO = new BillDAO();
    
    List<Mobile> allMobiles = mobileDAO.getAllMobiles();
    List<String> brands = mobileDAO.getAllBrands();
    List<Bill> allBills = billDAO.getAllBills();
    
    int totalMobiles = allMobiles.stream().mapToInt(Mobile::getQuantity).sum();
    int totalBrands = brands.size();
    double totalSales = allBills.stream().mapToDouble(Bill::getTotalAmount).sum();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - TILLU GADGETS 📱</title>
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
            <a href="LogoutServlet">Logout</a>
        </div>
    </nav>

    <div class="container">
        
        <% 
            String msg = request.getParameter("msg"); 
            if(msg != null) {
        %>
            <div class="success-msg"><%= msg %></div>
        <% } %>

        <!-- Stats Section -->
        <div class="stats-grid">
            <div class="stat-card glass-panel">
                <h3>Total Mobiles in Stock</h3>
                <p><%= totalMobiles %></p>
            </div>
            <div class="stat-card glass-panel">
                <h3>Brands Available</h3>
                <p><%= totalBrands %></p>
            </div>
            <div class="stat-card glass-panel">
                <h3>Total Sales (INR)</h3>
                <p>₹<%= String.format("%.2f", totalSales) %></p>
            </div>
        </div>

        <!-- Action Bar -->
        <div style="text-align: right; margin: 2rem 0; display: flex; justify-content: flex-end; gap: 10px;">
            <a href="addMobile.jsp" class="btn-glow" style="display: inline-block; width: auto; text-decoration: none; padding: 12px 24px;">+ Add New Mobile</a>
            <a href="addAccessory.jsp" class="btn-glow" style="display: inline-block; width: auto; text-decoration: none; padding: 12px 24px; background: linear-gradient(135deg, #8b5cf6, #6d28d9);">+ Add Accessory</a>
        </div>

        <!-- Brands Section -->
        <% for(String brand : brands) { %>
            <div class="brand-section">
                <h2><%= brand %></h2>
                <div class="mobile-grid">
                    <%
                        List<Mobile> brandMobiles = mobileDAO.getMobilesByBrand(brand);
                        for(Mobile m : brandMobiles) {
                            boolean isLow = m.getQuantity() < 5;
                            String imgSrc = m.getImageUrl();
                            if (imgSrc != null && !imgSrc.toLowerCase().startsWith("http")) {
                                imgSrc = request.getContextPath() + "/images/" + imgSrc;
                            }
                    %>
                    <div class="mobile-card glass-panel">
                        <img src="<%= imgSrc %>" alt="<%= m.getModel() %>" onerror="this.onerror=null; this.src='https://placehold.co/400x600/1a1a2e/ffffff.png?text=Not+Found';">
                        <h4><%= m.getModel() %></h4>
                        <div class="price">₹<%= String.format("%.2f", m.getPrice()) %></div>
                        <div class="stock <%= isLow ? "low-stock" : "" %>">
                            Stock: <%= m.getQuantity() %>
                        </div>
                        <div style="display: flex; gap: 10px; margin-top: 15px; width: 100%;">
                            <a href="editMobile.jsp?id=<%= m.getId() %>" class="btn-glow" style="flex: 1; background: linear-gradient(135deg, #10b981, #059669); text-align: center; text-decoration: none; padding: 10px; font-size: 1rem; margin-top: 0;">Edit</a>
                            <a href="deleteMobile?id=<%= m.getId() %>" class="btn-glow" style="flex: 1; background: linear-gradient(135deg, #ef4444, #dc2626); text-align: center; text-decoration: none; padding: 10px; font-size: 1rem; margin-top: 0;" onclick="return confirm('Are you sure you want to delete this mobile?');">Delete</a>
                        </div>
                    </div>
                    <% } %>
                </div>
            </div>
        <% } %>
        
    </div>

</body>
</html>
