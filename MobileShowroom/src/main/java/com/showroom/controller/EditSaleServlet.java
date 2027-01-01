package com.showroom.controller;
import com.showroom.dao.BillDAO;
import com.showroom.model.Bill;
import com.showroom.service.SalesService;
import com.showroom.util.Inputs;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/editSale")
public class EditSaleServlet extends HttpServlet {
    protected void doGet(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{
        try {
            int id=Inputs.integer(r.getParameter("id"),1,Integer.MAX_VALUE,"invoice");
            for(Bill b:new BillDAO().getAllBills()) if(b.getId()==id && "ACTIVE".equals(b.getStatus())) {
                r.setAttribute("sale",b);r.getRequestDispatcher("editSaleReport.jsp").forward(r,s);return;
            }
            s.sendError(404);
        }catch(IllegalArgumentException e){s.sendError(400);}
    }
    protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException{
        try{
            SalesService.revise(Inputs.integer(r.getParameter("id"),1,Integer.MAX_VALUE,"invoice"),
               r.getParameter("customerName"),Inputs.integer(r.getParameter("quantity"),1,10000,"quantity"));
            s.sendRedirect("report.jsp?success=Sale+updated");
        }catch(Exception e){s.sendRedirect("report.jsp?error=Sale+not+updated.+Check+stock+and+quantity.");}
    }
}
