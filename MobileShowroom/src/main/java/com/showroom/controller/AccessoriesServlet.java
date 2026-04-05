package com.showroom.controller;

import com.showroom.dao.AccessoryDAO;
import com.showroom.model.Accessory;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/AccessoriesServlet")
public class AccessoriesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        if (session.getAttribute("admin") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        AccessoryDAO accessoryDAO = new AccessoryDAO();
        List<Accessory> allAccessories = accessoryDAO.getAllAccessories();
        
        request.setAttribute("allAccessories", allAccessories);
        RequestDispatcher dispatcher = request.getRequestDispatcher("accessories.jsp");
        dispatcher.forward(request, response);
    }
}
