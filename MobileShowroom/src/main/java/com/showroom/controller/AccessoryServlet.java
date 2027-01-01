package com.showroom.controller;
import com.showroom.dao.AccessoryDAO;
import com.showroom.model.Accessory;
import com.showroom.util.Inputs;
import com.google.gson.Gson;
import java.math.BigDecimal;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
@WebServlet("/AccessoryServlet")
public class AccessoryServlet extends HttpServlet {
    protected void doGet(HttpServletRequest r,HttpServletResponse s)throws IOException{
        if(!"get_by_model".equals(r.getParameter("action"))){s.sendError(400);return;}
        s.setContentType("application/json;charset=UTF-8");
        s.getWriter().print(new Gson().toJson(new AccessoryDAO().getAccessoriesByModel(r.getParameter("model"))));
    }
    protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException{
        try {
            AccessoryDAO dao=new AccessoryDAO();
            if("stock".equals(r.getParameter("action"))) {
                int id=Inputs.integer(r.getParameter("id"),1,Integer.MAX_VALUE,"accessory");
                int stock=Inputs.integer(r.getParameter("stock"),0,1000000,"stock");
                if(!dao.setStock(id,stock))throw new IllegalArgumentException("Accessory not found.");
            }else if("add".equals(r.getParameter("action"))){
                String watts=r.getParameter("watts");
                Accessory a=new Accessory(0,Inputs.text(r.getParameter("name"),100,"name"),Inputs.text(r.getParameter("brand"),100,"brand"),
                    Inputs.text(r.getParameter("type"),50,"type"),watts==null||watts.trim().isEmpty()?null:Inputs.integer(watts,0,1000,"watts"),
                    Inputs.text(r.getParameter("model"),100,"compatible model"),
                    Inputs.decimal(r.getParameter("price"),BigDecimal.ZERO,new BigDecimal("99999999.99"),"price").doubleValue(),
                    Inputs.integer(r.getParameter("stock"),0,1000000,"stock"));
                if(!dao.addAccessory(a))throw new IllegalArgumentException("Accessory could not be saved.");
            }else{s.sendError(400);return;}
            s.sendRedirect("AccessoriesServlet?msg=Accessory+saved");
        }catch(IllegalArgumentException e){s.sendRedirect("AccessoriesServlet?error="+java.net.URLEncoder.encode(e.getMessage(),"UTF-8"));}
    }
}
