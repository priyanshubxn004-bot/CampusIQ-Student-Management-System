package in.campusiq.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
@Service
public class AuditService {
 private final JdbcTemplate db;
 public AuditService(JdbcTemplate db) { this.db=db; }
 public void log(String actor,String action,String type,Long id,String details) {
  db.update("INSERT INTO audit_logs(actor,action,entity_type,entity_id,details) VALUES(?,?,?,?,?)",
   actor,action,type,id,details);
 }
}
