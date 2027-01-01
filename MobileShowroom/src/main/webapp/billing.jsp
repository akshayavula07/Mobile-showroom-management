<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.util.Inputs" %>
<%@ page import="com.showroom.dao.MobileDAO, com.showroom.dao.AccessoryDAO, com.showroom.model.Mobile, com.showroom.model.Accessory, java.util.List" %>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    MobileDAO mobileDAO = new MobileDAO();
    List<Mobile> allMobiles = mobileDAO.getAllMobiles();
    List<String> brands = mobileDAO.getAllBrands();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Customer Billing - TILLU GADGETS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script>
        // Load Java data into JavaScript array for dynamic dropdowns
        const mobileData = <%= new com.google.gson.Gson().toJson(allMobiles) %>;

        let selectedAccessories = [];

        function onBrandChange() {
            const brand = document.getElementById("brand").value;
            const modelSelect = document.getElementById("model");
            modelSelect.innerHTML = '<option value="">-- Select Model --</option>';
            document.getElementById("price_display").value = "";
            document.getElementById("total_amount").value = "";
            document.getElementById("accessories_section").style.display = "none";
            selectedAccessories = [];
            renderSelectedAccessories();
            
            const models = mobileData.filter(m => m.brand === brand);
            models.forEach(m => {
                if(m.quantity > 0) {
                    const option = document.createElement("option");
                    option.value = m.id;
                    option.text = m.model + " (Stock: " + m.quantity + ")";
                    modelSelect.appendChild(option);
                }
            });
        }

        function onModelChange() {
            const mobileId = document.getElementById("model").value;
            const mobile = mobileData.find(m => m.id == mobileId);
            
            selectedAccessories = [];
            renderSelectedAccessories();
            
            if (mobile) {
                document.getElementById("price").value = mobile.price;
                document.getElementById("price_display").value = "₹ " + mobile.price.toFixed(2);
                renderAccessories(mobile.model);
            } else {
                document.getElementById("price_display").value = "";
                document.getElementById("accessories_section").style.display = "none";
            }
            calculateTotal();
        }

        async function renderAccessories(modelName) {
            const container = document.getElementById("accessories_list");
            container.innerHTML = "<p style='color: var(--text-muted);'>Loading...</p>";
            document.getElementById("accessories_section").style.display = "block";
            
            try {
                const response = await fetch("AccessoryServlet?action=get_by_model&model=" + encodeURIComponent(modelName));
                const matches = await response.json();
                
                container.innerHTML = "";
                
                if(!matches || matches.length === 0) {
                    document.getElementById("accessories_section").style.display = "none";
                    return;
                }
                
                matches.forEach(acc => {
                    const card = document.createElement("div");
                    card.className = "accessory-card";
                    let displayName = acc.name;
                    if (acc.watts && acc.watts > 0) {
                        displayName = acc.watts + "W " + acc.name;
                    }
                    const title = document.createElement("p"); title.className="acc-name"; title.textContent=displayName;
                    const price = document.createElement("p"); price.className="acc-price"; price.textContent="₹"+acc.price.toFixed(2);
                    const add = document.createElement("button"); add.type="button"; add.className="btn-glow"; add.textContent="+ Add";
                    add.addEventListener("click",()=>addAccessory(acc.id,displayName,acc.price,acc.stock));
                    card.append(title, price, add);
                    container.appendChild(card);
                });
            } catch (error) {
                console.error("Error fetching accessories:", error);
                document.getElementById("accessories_section").style.display = "none";
            }
        }

        function addAccessory(id, name, price, stock) {
            if (selectedAccessories.filter(a => a.id === id).length >= stock) { alert("No further stock for this accessory."); return; }
            selectedAccessories.push({ id, name, price });
            calculateTotal();
            renderSelectedAccessories();
        }

        function removeAccessory(index) {
            selectedAccessories.splice(index, 1);
            calculateTotal();
            renderSelectedAccessories();
        }

        function renderSelectedAccessories() {
            const container = document.getElementById("selected_accessories_list");
            container.innerHTML = "";
            
            if (selectedAccessories.length > 0) {
                selectedAccessories.forEach((acc, index) => {
                    const item = document.createElement("div");
                    item.style.display = "flex";
                    item.style.justifyContent = "space-between";
                    item.style.background = "var(--glass-panel)";
                    item.style.padding = "5px 10px";
                    item.style.borderRadius = "5px";
                    item.style.marginBottom = "5px";
                    item.style.border = "1px solid var(--border)";
                    item.style.color = "var(--text)";
                    
                    const label=document.createElement("span"); label.textContent=acc.name+" - ₹"+acc.price.toFixed(2);
                    const remove=document.createElement("button"); remove.type="button"; remove.textContent="Remove"; remove.addEventListener("click",()=>removeAccessory(index));
                    const input=document.createElement("input"); input.type="hidden"; input.name="accessoryIds"; input.value=acc.id;
                    item.append(label,remove,input);
                    container.appendChild(item);
                });
            }
        }

        function calculateTotal() {
            const price = parseFloat(document.getElementById("price").value) || 0;
            const qty = parseInt(document.getElementById("quantity").value) || 1;
            const gstRate = parseFloat(document.getElementById("gst").value) || 0;
            
            let total = price * qty;
            
            selectedAccessories.forEach(acc => {
                total += acc.price;
            });
            
            const gstAmount = total * (gstRate / 100);
            const finalTotal = total + gstAmount; 
            
            document.getElementById("total_amount_display").value = "₹ " + finalTotal.toFixed(2);
            document.getElementById("total_amount").value = finalTotal.toFixed(2);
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

    <div class="container" style="display: flex; justify-content: center; align-items: center; min-height: 80vh;">
        
        <div class="glass-panel" style="width: 100%; max-width: 800px; padding: 3rem;">
            <h2 style="text-align: center; margin-bottom: 2rem;">Customer Billing</h2>
            
            <% String error = request.getParameter("error"); if(error != null) { %>
                <div class="error-msg"><%= Inputs.escape(error) %></div>
            <% } %>

            <form action="BillingServlet" method="POST">
                <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
                <input type="hidden" name="action" value="process">
                <input type="hidden" name="price" id="price" value="0">
                <input type="hidden" name="total_amount" id="total_amount" value="0">
                
                <h3 style="margin-bottom: 1rem; color: var(--text-muted);">Customer Details</h3>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <input type="text" name="name" id="name" placeholder=" " required>
                        <label for="name">Customer Name</label>
                    </div>
                    <div class="form-group">
                        <input type="text" name="mobile" id="mobile" placeholder=" " required>
                        <label for="mobile">Mobile Number</label>
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <input type="email" name="email" id="email" maxlength="254" placeholder=" ">
                        <label for="email">Email Address (optional)</label>
                    </div>
                </div>
                <div class="form-group">
                    <textarea name="address" id="address" rows="2" placeholder=" " required></textarea>
                    <label for="address">Full Address</label>
                </div>

                <h3 style="margin: 2rem 0 1rem; color: var(--text-muted);">Product Selection</h3>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <select name="brand" id="brand" onchange="onBrandChange()" required>
                            <option value="">-- Select Brand --</option>
                            <% for(String brand : brands) { %>
                                <option value="<%= Inputs.escape(brand) %>"><%= Inputs.escape(brand) %></option>
                            <% } %>
                        </select>
                        <label for="brand" style="top: 0; font-size: 0.8rem; background: var(--background); padding: 0 5px; color: var(--primary);">Brand</label>
                    </div>
                    <div class="form-group">
                        <select name="mobile_id" id="model" onchange="onModelChange()" required>
                            <option value="">-- Select Model --</option>
                        </select>
                        <label for="model" style="top: 0; font-size: 0.8rem; background: var(--background); padding: 0 5px; color: var(--primary);">Model</label>
                    </div>
                </div>

                <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <input type="text" id="price_display" placeholder=" " readonly>
                        <label for="price_display">Unit Price</label>
                    </div>
                    <div class="form-group">
                        <input type="number" name="quantity" id="quantity" value="1" min="1" oninput="calculateTotal()" placeholder=" " required>
                        <label for="quantity">Quantity</label>
                    </div>
                    <div class="form-group">
                        <input type="number" name="gst" id="gst" step="0.01" min="0" max="100" value="18" placeholder=" " oninput="calculateTotal()" required>
                        <label for="gst">GST (%)</label>
                    </div>
                </div>
                
                <div id="selected_accessories_list" style="margin-top: 10px; margin-bottom: 20px;">
                    <!-- Appended items here -->
                </div>

                <div id="accessories_section" style="display: none; margin-top: 1rem; margin-bottom: 2rem; padding-top: 1rem; border-top: 1px solid var(--border);">
                    <h3 style="color: var(--primary); margin-bottom: 10px;">🔌 Available Accessories</h3>
                    <div id="accessories_list" class="accessories-container">
                        <!-- Cards here -->
                    </div>
                </div>

                <div class="form-group" style="margin-top: 1rem;">
                    <input type="text" id="total_amount_display" placeholder=" " readonly style="color: #22c55e; font-weight: bold; font-size: 1.2rem;">
                    <label for="total_amount_display">Final Total (Incl. GST)</label>
                </div>

                <% if (!com.showroom.util.DBConnection.isDemo()) { %><label><input type="checkbox" name="email_invoice" value="yes"> Email invoice to the customer (with permission)</label><% } %>
                <button type="submit" class="btn-glow" style="margin-top: 2rem; padding: 16px;">Generate Bill & Invoice</button>
            </form>
        </div>

    </div>

</body>
</html>
