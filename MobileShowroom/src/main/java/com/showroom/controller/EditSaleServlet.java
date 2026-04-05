package com.showroom.controller;

import com.showroom.dao.BillDAO;
import com.showroom.model.Bill;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/editSale")
public class EditSaleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            int id = Integer.parseInt(idParam);
            BillDAO billDAO = new BillDAO();
            Bill bill = billDAO.getBillById(id);
            if (bill != null) {
                // To display full information in the form, we should fetch it with all details.
                // Since getBillById merely gets basic ints, we need the customer name. 
                // Let's use the list to find it, or we could add another DAO method.
                // But the user can also just see what they are updating, or we can fetch the customer from CustomerDAO.
            }
            // For simplicity, let's look up the bill from getAllBills() so we get the JOINed data (customer name).
            for (Bill b : billDAO.getAllBills()) {
                if (b.getId() == id) {
                    request.setAttribute("sale", b);
                    request.getRequestDispatcher("editSaleReport.jsp").forward(request, response);
                    return;
                }
            }
        }
        response.sendRedirect("report.jsp");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String customerName = request.getParameter("customerName");
        int quantity = Integer.parseInt(request.getParameter("quantity"));
        double totalAmount = Double.parseDouble(request.getParameter("totalAmount"));

        BillDAO billDAO = new BillDAO();
        billDAO.updateBillAndCustomer(id, customerName, quantity, totalAmount);
        
        response.sendRedirect("report.jsp?success=Sale updated successfully");
    }
}
