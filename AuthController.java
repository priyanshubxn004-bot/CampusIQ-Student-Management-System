package in.campusiq.web;
import jakarta.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
public class AuthController {
 private final JdbcTemplate db; private final PasswordEncoder encoder;
 public AuthController(JdbcTemplate db,PasswordEncoder encoder){this.db=db;this.encoder=encoder;}
 @GetMapping("/login") String login(HttpSession session){return session.getAttribute("user")==null?"login":"redirect:/";}
 @PostMapping("/login") String authenticate(@RequestParam String username,@RequestParam String password,
  HttpSession session,Model model) {
  var rows=db.query("SELECT username,password_hash,role FROM users WHERE username=?",
   (rs,n)->new String[]{rs.getString(1),rs.getString(2),rs.getString(3)},username.trim());
  if(rows.isEmpty() || !encoder.matches(password,rows.get(0)[1])) {
   model.addAttribute("error","Invalid username or password."); return "login";
  }
  session.setAttribute("user",rows.get(0)[0]); session.setAttribute("role",rows.get(0)[2]);
  session.setMaxInactiveInterval(30*60); return "redirect:/";
 }
 @PostMapping("/logout") String logout(HttpSession session){session.invalidate();return "redirect:/login";}
}
