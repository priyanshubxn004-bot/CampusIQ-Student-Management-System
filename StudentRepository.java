package in.campusiq.repo;
import in.campusiq.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public class StudentRepository {
 private final JdbcTemplate db;
 public StudentRepository(JdbcTemplate db) { this.db = db; }
 private final RowMapper<Student> mapper = (rs,n) -> new Student(rs.getLong("id"),
  rs.getString("roll_no"),rs.getString("full_name"),rs.getString("email"),
  rs.getString("department"),rs.getInt("semester"),rs.getString("phone"),rs.getString("status"));
 public List<Student> search(String q) {
  String term = "%" + (q == null ? "" : q.trim()) + "%";
  return db.query("SELECT * FROM students WHERE roll_no LIKE ? OR full_name LIKE ? OR email LIKE ? OR department LIKE ? ORDER BY id DESC",
   mapper,term,term,term,term);
 }
 public Student find(long id) {
  return db.query("SELECT * FROM students WHERE id=?",mapper,id).stream().findFirst().orElse(null);
 }
 public void insert(Student s) {
  db.update("INSERT INTO students(roll_no,full_name,email,department,semester,phone,status) VALUES(?,?,?,?,?,?,?)",
   s.rollNo(),s.fullName(),s.email(),s.department(),s.semester(),s.phone(),s.status());
 }
 public void update(long id, Student s) {
  db.update("UPDATE students SET roll_no=?,full_name=?,email=?,department=?,semester=?,phone=?,status=? WHERE id=?",
   s.rollNo(),s.fullName(),s.email(),s.department(),s.semester(),s.phone(),s.status(),id);
 }
 public void delete(long id) { db.update("DELETE FROM students WHERE id=?",id); }
 public long count() { return db.queryForObject("SELECT COUNT(*) FROM students",Long.class); }
}
