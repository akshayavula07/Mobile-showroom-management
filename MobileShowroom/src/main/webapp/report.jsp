<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.util.Inputs" %>
<%@ page import="com.showroom.dao.BillDAO, com.showroom.model.Bill, java.util.List" %>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    BillDAO billDAO = new BillDAO();
    List<Bill> bills = billDAO.getAllBills();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reports - TILLU GADGETS</title>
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

    <div class="container">
        
        <div class="glass-panel">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem;">
                <h2>Sales Report</h2>
                <a href="ExportServlet" class="btn-glow" style="text-decoration: none; width: auto; padding: 10px 20px;">Export to Excel</a>
            </div>
            
            <% for(String key : new String[]{"error","success"}) { String message=request.getParameter(key); if(message!=null) { %><p class="<%= key.equals("error") ? "error-msg" : "success-msg" %>"><%= Inputs.escape(message) %></p><% }} %>
            <input aria-label="Search sales" placeholder="Search invoice, customer, or product" oninput="filterRows(this,'sales-table')" style="margin-bottom:1rem;width:100%;padding:.8rem">
            <div class="table-container">
                <table id="sales-table">
                    <thead>
                        <tr>
                            <th>Bill ID</th>
                            <th>Customer Name</th>
                            <th>Mobile Purchased</th>
                            <th>Qty</th>
                            <th>Total Amount (₹)</th>
                            <th>Date</th>
                            <th>Status</th><th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for(Bill b : bills) { %>
                        <tr>
                            <td>#<%= b.getId() %></td>
                            <td><%= Inputs.escape(b.getCustomer().getName()) %></td>
                            <td><%= Inputs.escape(b.getMobile().getBrand()) %> <%= Inputs.escape(b.getMobile().getModel()) %></td>
                            <td><%= b.getQuantity() %></td>
                            <td style="color: #22c55e; font-weight: bold;">₹<%= String.format("%.2f", b.getTotalAmount()) %></td>
                            <td><%= b.getBillDate() %></td><td><%= Inputs.escape(b.getStatus()) %></td>
                            <td>
                                <a href="BillingServlet?action=download&billId=<%= b.getId() %>" class="btn-outline" style="padding: 5px 10px; font-size: 0.9rem; margin-bottom: 5px; display: inline-block;">📄 Invoice</a>
                                <% if ("ACTIVE".equals(b.getStatus())) { %><div style="display: flex; gap: 5px; margin-top: 5px;">
                                    <a href="editSale?id=<%= b.getId() %>" class="btn btn-edit" title="Edit">
                                        ✏️ Update
                                    </a>
                                    <form action="deleteSale" method="POST" onsubmit="return confirm('Cancel this invoice and restore stock?');"><input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>"><input type="hidden" name="id" value="<%= b.getId() %>"><button type="submit" class="btn btn-delete">Cancel sale</button></form>
                                </div><% } %>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>

    </div>

<script>function filterRows(input,id){const q=input.value.toLowerCase();document.querySelectorAll("#"+id+" tbody tr").forEach(r=>r.hidden=!r.textContent.toLowerCase().includes(q));}</script></body>
</html>
