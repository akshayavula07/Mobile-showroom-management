<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.util.Inputs" %>
<%@ page import="com.showroom.dao.MobileDAO, com.showroom.model.Mobile" %>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    String idParam = request.getParameter("id");
    if (idParam == null || idParam.trim().isEmpty()) {
        response.sendRedirect("dashboard.jsp?error=Invalid Mobile ID");
        return;
    }
    int id; try { id = Integer.parseInt(idParam); } catch(NumberFormatException ex){response.sendError(400);return;}
    MobileDAO dao = new MobileDAO();
    Mobile mobile = dao.getMobileById(id);
    if (mobile == null) {
        response.sendRedirect("dashboard.jsp?error=Mobile not found");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Mobile - TILLU GADGETS</title>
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
            <h2 style="text-align: center; margin-bottom: 2rem;">Edit Mobile Details</h2>
            
            <% 
                String error = request.getParameter("error"); 
                if(error != null) {
            %>
                <div class="error-msg"><%= Inputs.escape(error) %></div>
            <% } %>

            <form action="MobileServlet" method="POST">
                <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
                <input type="hidden" name="action" value="edit">
                <input type="hidden" name="id" value="<%= mobile.getId() %>">
                
                <div class="form-group">
                    <input type="text" name="brand" id="brand" value="<%= Inputs.escape(mobile.getBrand()) %>" required autocomplete="off">
                    <label for="brand" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Brand</label>
                </div>
                
                <div class="form-group">
                    <input type="text" name="model" id="model" value="<%= Inputs.escape(mobile.getModel()) %>" required autocomplete="off">
                    <label for="model" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Model Name</label>
                </div>
                
                <div class="form-group">
                    <input type="number" step="0.01" name="price" id="price" value="<%= mobile.getPrice() %>" required autocomplete="off">
                    <label for="price" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Price (INR ₹)</label>
                </div>
                
                <div class="form-group">
                    <input type="number" name="quantity" id="quantity" value="<%= mobile.getQuantity() %>" required autocomplete="off">
                    <label for="quantity" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Quantity</label>
                </div>
                
                <div class="form-group">
                    <input type="text" name="image_url" id="image_url" value="<%= Inputs.escape(mobile.getImageUrl()) %>" required autocomplete="off">
                    <label for="image_url" style="top: -10px; left: 10px; font-size: 0.85rem; background: transparent; color: var(--secondary);">Packaged image filename</label>
                </div>
                
                <button type="submit" class="btn-glow">Save Changes</button>
            </form>
        </div>

    </div>

</body>
</html>
