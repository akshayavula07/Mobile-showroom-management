package com.showroom.controller;

import com.showroom.dao.*;
import com.showroom.model.*;
import com.showroom.service.SalesService;
import com.showroom.util.*;
import java.math.BigDecimal;
import java.util.*;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/BillingServlet")
public class BillingServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request,HttpServletResponse response)throws IOException {
        if(!"process".equals(request.getParameter("action"))){response.sendError(400);return;}
        try {
            int mobile=Inputs.integer(request.getParameter("mobile_id"),1,Integer.MAX_VALUE,"mobile");
            int qty=Inputs.integer(request.getParameter("quantity"),1,10000,"quantity");
            BigDecimal gst=Inputs.decimal(request.getParameter("gst"),BigDecimal.ZERO,new BigDecimal("100"),"GST");
            List<Integer> selected=new ArrayList<>();
            String[] ids=request.getParameterValues("accessoryIds");
            if(ids!=null) for(String id:ids) selected.add(Inputs.integer(id,1,Integer.MAX_VALUE,"accessory"));
            int billId=SalesService.checkout(request.getParameter("name"),request.getParameter("mobile"),
                request.getParameter("email"),request.getParameter("address"),mobile,qty,gst,selected);
            // Sending is optional and never part of the inventory transaction.
            String mailResult="skipped";
            if(!DBConnection.isDemo() && "yes".equals(request.getParameter("email_invoice"))) {
                try {
                    Bill b=new BillDAO().getBillById(billId);
                    Customer c=new CustomerDAO().getCustomerById(b.getCustomerId());
                    if(c.getEmail()!=null) mailResult=String.valueOf(EmailService.sendInvoiceEmail(c.getEmail(),c.getName(),
                        InvoiceGenerator.generateInvoicePDF(billId,getServletContext()),billId));
                }catch(Exception e){mailResult="false";getServletContext().log("Invoice email did not complete.");}
            }
            response.sendRedirect("invoice.jsp?billId="+billId+"&emailSent="+mailResult);
        }catch(IllegalArgumentException e){response.sendRedirect("billing.jsp?error="+java.net.URLEncoder.encode(e.getMessage(),"UTF-8"));}
        catch(Exception e){getServletContext().log("Billing transaction failed.",e);response.sendRedirect("billing.jsp?error=Unable+to+save+invoice");}
    }
    protected void doGet(HttpServletRequest request,HttpServletResponse response)throws IOException {
        if(!"download".equals(request.getParameter("action"))){response.sendError(400);return;}
        try {
            int id=Inputs.integer(request.getParameter("billId"),1,Integer.MAX_VALUE,"invoice");
            if(new BillDAO().getBillById(id)==null){response.sendError(404);return;}
            byte[] pdf=InvoiceGenerator.generateInvoicePDF(id,getServletContext());
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition","attachment; filename=\"Invoice_"+id+".pdf\"");
            response.setContentLength(pdf.length);
            response.getOutputStream().write(pdf);
        }catch(IllegalArgumentException e){response.sendError(400);}
        catch(Exception e){getServletContext().log("Invoice download failed",e);response.sendError(500,"Invoice could not be generated");}
    }
}
