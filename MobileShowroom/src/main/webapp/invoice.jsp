<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    String billId = request.getParameter("billId");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Invoice Generated - TILLU GADGETS 📱</title>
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

    <div class="container" style="display: flex; justify-content: center; align-items: center; min-height: 80vh;">
        
        <div class="invoice-box glass-panel">
            <h1>✓</h1>
            <h2 style="margin-bottom: 1rem;">Bill Generated Successfully!</h2>
            <p style="color: var(--text-muted); margin-bottom: 2rem;">Invoice #<%= billId %> has been generated and inventory has been updated.</p>
            
            <a href="BillingServlet?action=download&billId=<%= billId %>" class="btn-glow" style="display: inline-block; text-decoration: none; margin-bottom: 1rem; width: auto; padding: 15px 30px;">
                Download PDF Invoice
            </a>
            <br>
            <a href="billing.jsp" class="btn-outline">Create New Bill</a>
        </div>

    </div>

</body>
</html>
