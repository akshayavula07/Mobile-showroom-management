<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.util.Inputs" %>
<%@ page import="com.showroom.model.Accessory" %>
<%@ page import="java.util.List" %>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    List<Accessory> allAccessories = (List<Accessory>) request.getAttribute("allAccessories");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Accessories - TILLU GADGETS 📱</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .filter-btn {
            background: rgba(255, 255, 255, 0.1);
            border: 1px solid rgba(255, 255, 255, 0.2);
            color: #fff;
            padding: 8px 16px;
            border-radius: 20px;
            cursor: pointer;
            transition: 0.3s;
        }
        .filter-btn:hover, .filter-btn.active {
            background: var(--primary);
            border-color: var(--primary);
        }
        .glass-table {
            width: 100%;
            border-collapse: collapse;
            color: white;
            text-align: left;
        }
        .glass-table th, .glass-table td {
            padding: 12px 15px;
            border-bottom: 1px solid rgba(255, 255, 255, 0.1);
        }
        .glass-table th {
            background: rgba(255, 255, 255, 0.05);
            font-weight: 600;
            color: var(--primary);
        }
        .glass-table tr:hover {
            background: rgba(255, 255, 255, 0.05);
        }
        .icon-col {
            font-size: 1.2rem;
            text-align: center;
        }
    </style>
    <script>
        function filterAccessories(type, btn) {
            let rows = document.querySelectorAll(".acc-row");
            rows.forEach(row => {
                if (type === 'All' || row.dataset.type === type) {
                    row.style.display = "";
                } else {
                    row.style.display = "none";
                }
            });
            
            document.querySelectorAll(".filter-btn").forEach(b => b.classList.remove("active"));
            btn.classList.add("active");
        }
    </script>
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

    <div class="container"><% String err=request.getParameter("error");if(err!=null){ %><p class="error-msg"><%= Inputs.escape(err) %></p><% } %>
        
        <% 
            String msg = request.getParameter("msg"); 
            if(msg != null) {
        %>
            <div class="success-msg"><%= Inputs.escape(msg) %></div>
        <% } %>

        <div style="display: flex; justify-content: space-between; align-items: center; margin: 2rem 0;">
            <h2 style="color: var(--text);">🔌 Accessories Inventory</h2>
            <div style="display: flex; gap: 10px;">
                <button class="filter-btn active" onclick="filterAccessories('All', this)">All</button>
                <button class="filter-btn" onclick="filterAccessories('Charger', this)">⚡ Chargers</button>
                <button class="filter-btn" onclick="filterAccessories('Headphones', this)">🎧 Headphones</button>
                <button class="filter-btn" onclick="filterAccessories('Case', this)">📱 Cases</button>
                <a href="addAccessory.jsp" class="btn-glow" style="margin-left: 20px; padding: 8px 20px;">+ Add New</a>
            </div>
        </div>

        <div class="glass-panel" style="overflow-x: auto;">
            <% if (allAccessories != null && !allAccessories.isEmpty()) { %>
            <table class="glass-table">
                <thead>
                    <tr>
                        <th style="width: 50px;">Type</th>
                        <th>Name</th>
                        <th>Brand</th>
                        <th>Model</th>
                        <th>Watts</th>
                        <th>Price</th>
                        <th>Stock</th><th>Update stock</th>
                    </tr>
                </thead>
                <tbody>
                    <% 
                    for(Accessory acc : allAccessories) { 
                        String icon = "🔌";
                        if("Charger".equals(acc.getType())) icon = "⚡";
                        else if("Headphones".equals(acc.getType())) icon = "🎧";
                        else if("Case".equals(acc.getType())) icon = "📱";
                    %>
                    <tr class="acc-row" data-type="<%= Inputs.escape(acc.getType()) %>">
                        <td class="icon-col"><%= icon %></td>
                        <td style="font-weight: bold;"><%= Inputs.escape(acc.getName()) %></td>
                        <td><%= Inputs.escape(acc.getBrand()) %></td>
                        <td><%= Inputs.escape(acc.getModel()) %></td>
                        <td><%= acc.getWatts() != null ? acc.getWatts() + "W" : "-" %></td>
                        <td style="color: #10b981; font-weight: bold;">₹<%= String.format("%.2f", acc.getPrice()) %></td>
                        <td>
                            <% if (acc.getStock() < 5) { %>
                                <span style="color: #ef4444; font-weight: bold;"><%= acc.getStock() %> (Low)</span>
                            <% } else { %>
                                <%= acc.getStock() %>
                            <% } %>
                        </td><td><form action="AccessoryServlet" method="POST"><input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>"><input type="hidden" name="action" value="stock"><input type="hidden" name="id" value="<%= acc.getId() %>"><input aria-label="New stock" name="stock" type="number" min="0" max="1000000" value="<%= acc.getStock() %>" required style="width:6rem"><button type="submit">Save</button></form></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
            <% } else { %>
            <p style="text-align: center; padding: 2rem; color: var(--text-muted);">No accessories found in the database.</p>
            <% } %>
        </div>
        
    </div>

</body>
</html>
