<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.util.Inputs" %>
<%@ page import="com.showroom.model.Bill" %>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    Bill sale = (Bill) request.getAttribute("sale");
    if (sale == null) {
        response.sendRedirect("report.jsp?error=Invalid Sale ID");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Sale - TILLU GADGETS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="bg-gradients"></div>

    <nav class="navbar glass-panel" style="border-radius: 0; border-top: none; border-left: none; border-right: none;">
        <div class="nav-brand">TILLU GADGETS 📱</div>
        <div class="nav-links">
            <a href="dashboard.jsp">Dashboard</a>
            <a href="addMobile.jsp">Inventory</a>
            <a href="billing.jsp">Billing</a>
            <a href="report.jsp">Reports</a>
            <a href="customers.jsp">Customers</a><form action="LogoutServlet" method="POST" class="nav-logout"><input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>"><button type="submit">Logout</button></form>
        </div>
    </nav>

    <div class="container" style="display: flex; justify-content: center; align-items: center; min-height: 80vh;">
        
        <div class="glass-panel" style="width: 100%; max-width: 500px; padding: 3rem;">
            <h2 style="text-align: center; margin-bottom: 2rem;">✏️ Edit Sale Details</h2>
            
            <% 
                String error = request.getParameter("error"); 
                if(error != null) {
            %>
                <div class="error-msg"><%= Inputs.escape(error) %></div>
            <% } %>

            <form action="editSale" method="POST">
                <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
                <input type="hidden" name="id" value="<%= sale.getId() %>">
                
                <div class="form-group">
                    <input type="text" name="customerName" id="customerName" value="<%= Inputs.escape(sale.getCustomer().getName()) %>" required autocomplete="off">
                    <label for="customerName" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Customer Name</label>
                </div>
                
                <div class="form-group">
                    <input type="number" name="quantity" id="quantity" value="<%= sale.getQuantity() %>" required autocomplete="off">
                    <label for="quantity" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Quantity</label>
                </div>
                
                <div class="form-group">
                    <input type="number" step="0.01" id="totalAmount" readonly value="<%= sale.getTotalAmount() %>" required autocomplete="off">
                    <label for="totalAmount" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Previous total (recalculated on save)</label>
                </div>
                
                <button type="submit" class="btn-glow">Save Changes</button>
            </form>
            <div style="text-align: center; margin-top: 1.5rem;">
                <a href="report.jsp" style="color: var(--text-muted); text-decoration: none;">← Back to Reports</a>
            </div>
        </div>

    </div>

</body>
</html>
