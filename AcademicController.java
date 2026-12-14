package in.campusiq.web;
import jakarta.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
@Controller
public class AcademicController {
 private final JdbcTemplate db;
 public AcademicController(JdbcTemplate db){this.db=db;}
 @GetMapping("/academics") String academics(Model m){
  m.addAttribute("courses",db.queryForList("SELECT * FROM courses ORDER BY code"));
  m.addAttribute("students",db.queryForList("SELECT id,roll_no,full_name FROM students ORDER BY full_name"));
  m.addAttribute("attendance",db.queryForList("SELECT a.id,s.roll_no,s.full_name,c.code,a.class_date,a.status FROM attendance a JOIN students s ON s.id=a.student_id JOIN courses c ON c.id=a.course_id ORDER BY a.class_date DESC,a.id DESC LIMIT 20"));
  m.addAttribute("results",db.queryForList("SELECT r.id,s.roll_no,s.full_name,c.code,r.assessment,r.marks,r.max_marks FROM results r JOIN students s ON s.id=r.student_id JOIN courses c ON c.id=r.course_id ORDER BY r.id DESC LIMIT 20"));
  return "academics";
 }
 @PostMapping("/attendance") String attendance(@RequestParam long studentId,@RequestParam long courseId,
  @RequestParam String classDate,@RequestParam String status,HttpSession session){
  if(!status.equals("PRESENT")&&!status.equals("ABSENT"))throw new IllegalArgumentException("Invalid attendance status");
  db.update("INSERT INTO attendance(student_id,course_id,class_date,status,marked_by) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE status=VALUES(status),marked_by=VALUES(marked_by)",
   studentId,courseId,LocalDate.parse(classDate),status,session.getAttribute("user"));
  return "redirect:/academics";
 }
 @PostMapping("/results") String result(@RequestParam long studentId,@RequestParam long courseId,
  @RequestParam String assessment,@RequestParam double marks,@RequestParam double maxMarks){
  if(assessment.isBlank()||maxMarks<=0||marks<0||marks>maxMarks)throw new IllegalArgumentException("Check assessment and marks.");
  db.update("INSERT INTO results(student_id,course_id,assessment,marks,max_marks) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE marks=VALUES(marks),max_marks=VALUES(max_marks)",
   studentId,courseId,assessment.trim(),marks,maxMarks);
  return "redirect:/academics";
 }
 @GetMapping("/analytics") String analytics(Model m){
  m.addAttribute("performance",db.queryForList("SELECT s.roll_no,s.full_name,COALESCE(ROUND(100*SUM(a.status='PRESENT')/NULLIF(COUNT(a.id),0),1),0) attendance_pct, COALESCE(ROUND(AVG(100*r.marks/NULLIF(r.max_marks,0)),1),0) average_score FROM students s LEFT JOIN attendance a ON a.student_id=s.id LEFT JOIN results r ON r.student_id=s.id GROUP BY s.id,s.roll_no,s.full_name ORDER BY attendance_pct ASC"));
  m.addAttribute("logs",db.queryForList("SELECT actor,action,entity_type,details,created_at FROM audit_logs ORDER BY id DESC LIMIT 12"));
  return "analytics";
 }
 @GetMapping("/students/export") @ResponseBody String export(){
  var rows=db.queryForList("SELECT roll_no,full_name,email,department,semester,phone,status FROM students ORDER BY roll_no");
  StringBuilder csv=new StringBuilder("Roll No,Full Name,Email,Department,Semester,Phone,Status\n");
  for(var r:rows){csv.append(r.values().stream().map(v->"\""+String.valueOf(v==null?"":v).replace("\"","\"\"")+"\"").reduce((a,b)->a+","+b).orElse("")).append("\n");}
  return csv.toString();
 }
}
