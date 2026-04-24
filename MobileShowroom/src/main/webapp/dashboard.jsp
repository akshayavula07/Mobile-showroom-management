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
                    <%
                        // Generate dynamic specification data based on the requested requirements!
                        String display = m.getBrand().equalsIgnoreCase("Apple") ? "6.1-inch Super Retina XDR" : "6.5-inch Dynamic AMOLED 2X";
                        if(m.getModel().contains("Pro Max") || m.getModel().contains("Ultra") || m.getModel().contains("Plus")) display = "6.7-inch Large Screen";

                        String processor = m.getBrand().equalsIgnoreCase("Apple") ? ((m.getModel().contains("15") || m.getModel().contains("14 Pro")) ? "A17/A16 Bionic Chip" : "A15 Bionic Chip") 
                                         : (m.getBrand().equalsIgnoreCase("Samsung") ? "Snapdragon 8 Gen 2 / Exynos" : "MediaTek Dimensity / Snapdragon");

                        String ramStorage = m.getModel().contains("Pro") ? "8GB RAM | 256GB/512GB Storage" : "6GB/8GB RAM | 128GB Storage";
                        
                        String camera = m.getBrand().equalsIgnoreCase("Apple") ? (m.getModel().contains("Pro") ? "48MP Main + 12MP Ultra Wide + 12MP Telephoto" : "12MP Dual Camera System")
                                      : "50MP Main + OIS + Ultra Wide Setup";

                        String battery = m.getBrand().equalsIgnoreCase("Apple") ? "All-Day Battery Setup (Fast Charge)" : "5000mAh Battery with Super Fast Charging";

                        String mockDesc = "The " + m.getBrand() + " " + m.getModel() + " delivers unparalleled performance, premium design, and cutting edge camera technology.";
                        String mockFeatures = "Display Size: " + display + " | Processor: " + processor + " | RAM & Storage: " + ramStorage + " | Camera Details: " + camera + " | Battery Capacity: " + battery;
                    %>
                    <div class="mobile-card glass-panel">
                        <img src="<%= imgSrc %>" 
                             alt="<%= m.getModel() %>" 
                             onerror="this.onerror=null; this.src='https://placehold.co/400x600/1a1a2e/ffffff.png?text=Not+Found';"
                             data-id="<%= m.getId() %>"
                             data-name="<%= m.getBrand() %> <%= m.getModel() %>"
                             data-price="₹<%= String.format("%.2f", m.getPrice()) %>"
                             data-desc="<%= mockDesc %>"
                             data-features="<%= mockFeatures %>"
                             aria-label="Preview details for <%= m.getModel() %>"
                             role="button"
                        >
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
                    var featuresArr = img.dataset.features.split('|');
                    for (var i = 0; i < featuresArr.length; i++) {
                        featuresHtml += "<li>" + featuresArr[i] + "</li>";
                    }

                    tooltip.innerHTML = 
                        "<h3 class='hp-title'>" + img.dataset.name + "</h3>" +
                        "<div class='hp-price'>" + img.dataset.price + "</div>" +
                        "<p class='hp-desc'>" + img.dataset.desc + "</p>" +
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
