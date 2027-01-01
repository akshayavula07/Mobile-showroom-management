package com.showroom.security;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@WebFilter(urlPatterns={"/*"}, dispatcherTypes={DispatcherType.REQUEST})
public class RequestGuard implements Filter {
    public void init(FilterConfig config) {}
    public void destroy() {}
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest)req;
        HttpServletResponse s = (HttpServletResponse)res;
        r.setCharacterEncoding("UTF-8");
        s.setHeader("X-Content-Type-Options", "nosniff");
        s.setHeader("X-Frame-Options", "DENY");
        s.setHeader("Referrer-Policy", "same-origin");
        String path = r.getServletPath();
        if (path.startsWith("/css/") || path.startsWith("/images/")) { chain.doFilter(req,res); return; }
        s.setHeader("Cache-Control", "no-store");
        HttpSession session = r.getSession();
        if (session.getAttribute("csrf") == null) {
            byte[] token = new byte[32]; new SecureRandom().nextBytes(token);
            session.setAttribute("csrf", Base64.getUrlEncoder().withoutPadding().encodeToString(token));
        }
        boolean login = path.equals("/login.jsp") || path.equals("/LoginServlet") || path.equals("/index.jsp") || path.equals("/") || path.isEmpty();
        if (!login && session.getAttribute("admin") == null) { s.sendRedirect(r.getContextPath()+"/login.jsp"); return; }
        if ("POST".equals(r.getMethod()) && !session.getAttribute("csrf").equals(r.getParameter("csrf"))) {
            s.sendError(403, "Invalid or expired form token"); return;
        }
        chain.doFilter(req,res);
    }
}
