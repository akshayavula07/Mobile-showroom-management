<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.util.Inputs" %>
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
    double totalSales = allBills.stream().filter(b -> "ACTIVE".equals(b.getStatus())).mapToDouble(Bill::getTotalAmount).sum();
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
            <a href="customers.jsp">Customers</a><form action="LogoutServlet" method="POST" class="nav-logout"><input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>"><button type="submit">Logout</button></form>
        </div>
    </nav>

    <div class="container">
        <% String err = request.getParameter("error"); if(err != null) { %><p class="error-msg"><%= Inputs.escape(err) %></p><% } %>
        
        <% 
            String msg = request.getParameter("msg"); 
            if(msg != null) {
        %>
            <div class="success-msg"><%= Inputs.escape(msg) %></div>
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
                <h2><%= Inputs.escape(brand) %></h2>
                <div class="mobile-grid">
                    <%
                        List<Mobile> brandMobiles = mobileDAO.getMobilesByBrand(brand);
                        for(Mobile m : brandMobiles) {
                            boolean isLow = m.getQuantity() < 5;
                            String imgSrc = m.getImageUrl();
                            if (imgSrc != null && imgSrc.matches("[A-Za-z0-9_. -]+") && !imgSrc.contains("..")) {
                                imgSrc = request.getContextPath() + "/images/" + imgSrc;
                            } else { imgSrc = "images/logo.png"; }
                    %>
                    <%
                        String mockDesc = m.getBrand() + " " + m.getModel() + " — inventory record.";
                        String mockFeatures = "Stock: " + m.getQuantity() + " units | Product ID: " + m.getId();
                    %>
                    <div class="mobile-card glass-panel">
                        <img src="<%= Inputs.escape(imgSrc) %>"
                             alt="<%= Inputs.escape(m.getModel()) %>"
                             onerror="this.onerror=null; this.src='images/logo.png';"
                             data-id="<%= m.getId() %>"
                             data-name="<%= Inputs.escape(m.getBrand()) %> <%= Inputs.escape(m.getModel()) %>"
                             data-price="₹<%= String.format("%.2f", m.getPrice()) %>"
                             data-desc="<%= Inputs.escape(mockDesc) %>"
                             data-features="<%= Inputs.escape(mockFeatures) %>"
                             aria-label="Preview details for <%= Inputs.escape(m.getModel()) %>"
                             role="button"
                        >
                        <div class="price">₹<%= String.format("%.2f", m.getPrice()) %></div>
                        <div class="stock <%= isLow ? "low-stock" : "" %>">
                            Stock: <%= m.getQuantity() %>
                        </div>
                        <div style="display: flex; gap: 10px; margin-top: 15px; width: 100%;">
                            <a href="editMobile.jsp?id=<%= m.getId() %>" class="btn-glow" style="flex: 1; background: linear-gradient(135deg, #10b981, #059669); text-align: center; text-decoration: none; padding: 10px; font-size: 1rem; margin-top: 0;">Edit</a>
                            <form action="deleteMobile" method="POST" onsubmit="return confirm('Delete this unsold mobile?');"><input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>"><input type="hidden" name="id" value="<%= m.getId() %>"><button type="submit" class="btn btn-delete">Delete</button></form>
                        </div>
                    </div>
                    <% } %>
                </div>
            </div>
        <% } %>
        
    </div>

    <script>
    document.addEventListener("DOMContentLoaded", function() {
        let hoverTimer;
        let hideTimer;
        let currentCard = null;

        // Create the tooltip container once
        const tooltip = document.createElement("div");
        tooltip.className = "hover-preview-card";
        document.body.appendChild(tooltip);

        const triggers = document.querySelectorAll(".mobile-card img");

        triggers.forEach(img => {
            // Accessibility
            img.tabIndex = 0;

            const showTooltip = (e) => {
                clearTimeout(hideTimer);
                hoverTimer = setTimeout(() => {
                    const rect = img.getBoundingClientRect();
                    
                    // Populate tooltip without using JS template literals to avoid JSP EL conflicts
                    var featuresHtml = "";
                    const safe = value => { const el = document.createElement("span"); el.textContent = value; return el.innerHTML; };
                    var featuresArr = img.dataset.features.split('|');
                    for (var i = 0; i < featuresArr.length; i++) {
                        featuresHtml += "<li>" + safe(featuresArr[i]) + "</li>";
                    }

                    tooltip.innerHTML = 
                        "<h3 class='hp-title'>" + safe(img.dataset.name) + "</h3>" +
                        "<div class='hp-price'>" + safe(img.dataset.price) + "</div>" +
                        "<p class='hp-desc'>" + safe(img.dataset.desc) + "</p>" +
                        "<ul class='hp-features'>" + featuresHtml + "</ul>" +
                        "<a href='editMobile.jsp?id=" + img.dataset.id + "' class='btn-view-more'>View Details</a>";

                    // Calculate position
                    let top = rect.top + window.scrollY;
                    let left = rect.right + 20 + window.scrollX;

                    // Adjust if off-screen right
                    if (left + 280 > window.innerWidth) {
                        left = rect.left - 280 + window.scrollX;
                        // Avoid hiding behind left edge
                        if (left < 0) left = 10;
                    }

                    tooltip.style.top = top + "px";
                    tooltip.style.left = left + "px";
                    tooltip.classList.add("show");
                    currentCard = img;
                }, 200); // 200ms delay
            };

            const hideTooltip = () => {
                clearTimeout(hoverTimer);
                hideTimer = setTimeout(() => {
                    tooltip.classList.remove("show");
                    currentCard = null;
                }, 100); // Small buffer to allow moving cursor to tooltip
            };

            // Pointer/Mouse events
            img.addEventListener('mouseenter', showTooltip);
            img.addEventListener('mouseleave', hideTooltip);
            img.addEventListener('focus', showTooltip); // Keyboard accessibility
            img.addEventListener('blur', hideTooltip);

            // Mobile fallback
            img.addEventListener('click', (e) => {
                if(window.innerWidth <= 768) {
                    e.preventDefault(); // Stop default navigation if wrapped in <a>
                    tooltip.classList.contains("show") && currentCard === img ? hideTooltip() : showTooltip(e);
                }
            });
        });

        // Keep tooltip open if hovering over the tooltip itself
        tooltip.addEventListener('mouseenter', () => clearTimeout(hideTimer));
        tooltip.addEventListener('mouseleave', () => {
            hideTimer = setTimeout(() => tooltip.classList.remove("show"), 100);
        });
    });
    </script>
</body>
</html>
