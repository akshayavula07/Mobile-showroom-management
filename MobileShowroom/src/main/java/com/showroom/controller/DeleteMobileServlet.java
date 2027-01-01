package com.showroom.controller;

import com.showroom.dao.MobileDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/deleteMobile")
public class DeleteMobileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            try {
                int id = Integer.parseInt(idParam);
                MobileDAO mobileDAO = new MobileDAO();
                boolean isDeleted = mobileDAO.deleteMobile(id);
                if (isDeleted) {
                    response.sendRedirect("dashboard.jsp?msg=Mobile Deleted Successfully");
                } else {
                    response.sendRedirect("dashboard.jsp?msg=Cannot delete a mobile with invoices");
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("dashboard.jsp?msg=Invalid ID");
            }
        } else {
            response.sendRedirect("dashboard.jsp");
        }
    }
}
