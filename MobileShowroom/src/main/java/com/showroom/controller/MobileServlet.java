package com.showroom.controller;

import com.showroom.dao.MobileDAO;
import com.showroom.model.Mobile;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/MobileServlet")
public class MobileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private MobileDAO mobileDAO;

    public void init() {
        mobileDAO = new MobileDAO();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            String brand = request.getParameter("brand");
            String model = request.getParameter("model");
            double price = Double.parseDouble(request.getParameter("price"));
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            String imageUrl = request.getParameter("image_url");

            Mobile mobile = new Mobile(0, brand, model, price, quantity, imageUrl);
            
            if (mobileDAO.addMobile(mobile)) {
                response.sendRedirect("dashboard.jsp?msg=Mobile Added Successfully");
            } else {
                response.sendRedirect("addMobile.jsp?error=Failed to add mobile");
            }
        } else if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            String brand = request.getParameter("brand");
            String model = request.getParameter("model");
            double price = Double.parseDouble(request.getParameter("price"));
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            String imageUrl = request.getParameter("image_url");

            Mobile mobile = new Mobile(id, brand, model, price, quantity, imageUrl);
            
            if (mobileDAO.updateMobile(mobile)) {
                response.sendRedirect("dashboard.jsp?msg=Mobile Updated Successfully");
            } else {
                response.sendRedirect("editMobile.jsp?id=" + id + "&error=Failed to update mobile");
            }
        }
    }
}
