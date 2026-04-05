package com.showroom.controller;

import com.showroom.dao.AccessoryDAO;
import com.showroom.model.Accessory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.google.gson.Gson;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/AccessoryServlet")
public class AccessoryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("get_by_model".equals(action)) {
            String model = request.getParameter("model");
            AccessoryDAO dao = new AccessoryDAO();
            List<Accessory> accessories = dao.getAccessoriesByModel(model);
            
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            
            PrintWriter out = response.getWriter();
            Gson gson = new Gson();
            out.print(gson.toJson(accessories));
            out.flush();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            String name = request.getParameter("name");
            String brand = request.getParameter("brand");
            String type = request.getParameter("type");
            String wattsStr = request.getParameter("watts");
            Integer watts = null;
            if (wattsStr != null && !wattsStr.trim().isEmpty()) {
                watts = Integer.parseInt(wattsStr);
            }
            String model = request.getParameter("model");
            double price = Double.parseDouble(request.getParameter("price"));
            int stock = Integer.parseInt(request.getParameter("stock"));

            Accessory accessory = new Accessory(0, name, brand, type, watts, model, price, stock);
            AccessoryDAO dao = new AccessoryDAO();
            boolean added = dao.addAccessory(accessory);

            if (added) {
                response.sendRedirect("addAccessory.jsp?msg=Accessory Added Successfully");
            } else {
                response.sendRedirect("addAccessory.jsp?error=Failed to Add Accessory");
            }
        }
    }
}
