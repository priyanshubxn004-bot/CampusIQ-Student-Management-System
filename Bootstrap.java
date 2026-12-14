package in.campusiq.config;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class Bootstrap {
 @Bean CommandLineRunner createFirstAdmin(JdbcTemplate db, PasswordEncoder encoder) {
  return args -> {
   Integer count = db.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
   if (count != null && count == 0) {
    String username = System.getenv().getOrDefault("ADMIN_USER", "admin");
    String password = System.getenv().getOrDefault("ADMIN_PASSWORD", "ChangeMe123!");
    db.update("INSERT INTO users(username,password_hash,role) VALUES(?,?,?)",
      username, encoder.encode(password), "ADMIN");
    System.out.println("CampusIQ first admin created. Username: " + username +
      ". Set ADMIN_PASSWORD before production use.");
   }
  };
 }
}
