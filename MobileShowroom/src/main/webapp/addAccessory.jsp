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
    <title>Add Accessory - TILLU GADGETS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script>
        function checkType() {
            var type = document.getElementById("type").value;
            var wattsInput = document.getElementById("watts");
            if (type === "Charger") {
                wattsInput.disabled = false;
                wattsInput.placeholder = " ";
            } else {
                wattsInput.disabled = true;
                wattsInput.value = "";
                wattsInput.placeholder = "N/A for " + type;
            }
        }
    </script>
</head>
<body onload="checkType()">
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
        
        <div class="glass-panel" style="width: 100%; max-width: 600px; padding: 3rem;">
            <h2 style="text-align: center; margin-bottom: 2rem;">🔌 Add Accessory</h2>
            
            <% String error = request.getParameter("error"); if(error != null) { %>
                <div class="error-msg"><%= Inputs.escape(error) %></div>
            <% } %>
            <% String msg = request.getParameter("msg"); if(msg != null) { %>
                <div class="success-msg"><%= Inputs.escape(msg) %></div>
            <% } %>

            <form action="AccessoryServlet" method="POST">
                <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
                <input type="hidden" name="action" value="add">
                
                <div class="form-group">
                    <input type="text" name="name" id="name" placeholder=" " required autocomplete="off">
                    <label for="name">Accessory Name (e.g. 20W USB-C Adapter)</label>
                </div>

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <input type="text" name="brand" id="brand" placeholder=" " required autocomplete="off">
                        <label for="brand">Brand</label>
                    </div>
                    <div class="form-group">
                        <select name="type" id="type" onchange="checkType()" required>
                            <option value="Charger">Charger</option>
                            <option value="Headphones">Headphones</option>
                            <option value="Case">Case</option>
                            <option value="Screen Protector">Screen Protector</option>
                        </select>
                        <label for="type" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Type</label>
                    </div>
                </div>

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <input type="number" name="watts" id="watts" placeholder=" ">
                        <label for="watts">Watts</label>
                    </div>
                    <div class="form-group">
                        <input type="text" name="model" id="model" placeholder=" " required autocomplete="off">
                        <label for="model">Model</label>
                    </div>
                </div>
                
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <input type="number" step="0.01" name="price" id="price" placeholder=" " required autocomplete="off">
                        <label for="price">Price (INR ₹)</label>
                    </div>
                    <div class="form-group">
                        <input type="number" name="stock" id="stock" placeholder=" " required autocomplete="off">
                        <label for="stock">Stock Quantity</label>
                    </div>
                </div>
                
                <button type="submit" class="btn-glow" style="margin-top: 1rem;">➕ Add Accessory</button>
            </form>
        </div>

    </div>

</body>
</html>
