package in.campusiq.web;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
@Component
public class AuthInterceptor implements HandlerInterceptor {
 public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler)throws Exception{
  String path=req.getRequestURI();
  if(path.equals("/login") || path.startsWith("/css/") || path.equals("/favicon.ico")) return true;
  if(req.getSession(false)==null || req.getSession(false).getAttribute("user")==null){
   res.sendRedirect("/login"); return false;
  }
  return true;
 }
}
