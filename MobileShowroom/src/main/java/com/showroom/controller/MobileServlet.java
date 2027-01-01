package com.showroom.controller;
import com.showroom.dao.MobileDAO;
import com.showroom.model.Mobile;
import com.showroom.util.Inputs;
import java.math.BigDecimal;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
@WebServlet("/MobileServlet")
public class MobileServlet extends HttpServlet {
    protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException{
        try{
            String action=r.getParameter("action");
            boolean edit="edit".equals(action);
            if(!edit && !"add".equals(action)){s.sendError(400);return;}
            int id=edit?Inputs.integer(r.getParameter("id"),1,Integer.MAX_VALUE,"mobile"):0;
            String image=r.getParameter("image_url");
            if(image==null||!image.matches("[A-Za-z0-9_. -]{1,100}")||image.contains(".."))
                throw new IllegalArgumentException("Choose a packaged image filename.");
            Mobile m=new Mobile(id,Inputs.text(r.getParameter("brand"),100,"brand"),Inputs.text(r.getParameter("model"),100,"model"),
                Inputs.decimal(r.getParameter("price"),BigDecimal.ZERO,new BigDecimal("99999999.99"),"price").doubleValue(),
                Inputs.integer(r.getParameter("quantity"),0,1000000,"stock"),image);
            MobileDAO dao=new MobileDAO();
            if(edit?dao.updateMobile(m):dao.addMobile(m))s.sendRedirect("dashboard.jsp?msg=Mobile+saved");
            else s.sendRedirect("dashboard.jsp?error=Mobile+could+not+be+saved");
        }catch(IllegalArgumentException e){s.sendRedirect("dashboard.jsp?error="+java.net.URLEncoder.encode(e.getMessage(),"UTF-8"));}
    }
}
