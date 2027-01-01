package com.showroom.controller;
import com.showroom.service.SalesService;
import com.showroom.util.Inputs;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
@WebServlet("/deleteSale")
public class DeleteSaleServlet extends HttpServlet {
    protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException{
        try {SalesService.cancel(Inputs.integer(r.getParameter("id"),1,Integer.MAX_VALUE,"invoice"));
            s.sendRedirect("report.jsp?success=Sale+cancelled+and+stock+restored");
        }catch(Exception e){s.sendRedirect("report.jsp?error=Cancellation+failed");}
    }
}
