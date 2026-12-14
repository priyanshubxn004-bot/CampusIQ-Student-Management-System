package in.campusiq.web;
import in.campusiq.model.Student;
import in.campusiq.repo.StudentRepository;
import in.campusiq.service.AuditService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
public class StudentController {
 private final StudentRepository students; private final AuditService audit; private final org.springframework.jdbc.core.JdbcTemplate jdbc;
 public StudentController(StudentRepository students,AuditService audit,org.springframework.jdbc.core.JdbcTemplate jdbc){this.students=students;this.audit=audit;this.jdbc=jdbc;}
 @GetMapping("/") String dashboard(Model m){
  m.addAttribute("studentCount",students.count());
  m.addAttribute("courseCount",studentsCount("courses"));
  m.addAttribute("attendanceCount",studentsCount("attendance"));
  m.addAttribute("riskCount",studentsCount("risk"));
  m.addAttribute("recent",students.search("").stream().limit(6).toList());
  return "dashboard";
 }
 private long studentsCount(String table){
  return switch(table){
   case "courses" -> studentsCountQuery("SELECT COUNT(*) FROM courses");
   case "attendance" -> studentsCountQuery("SELECT COUNT(*) FROM attendance");
   default -> studentsCountQuery("SELECT COUNT(*) FROM (SELECT student_id FROM attendance GROUP BY student_id HAVING SUM(status='PRESENT')/COUNT(*) < 0.75) x");
  };
 }
 private long studentsCountQuery(String sql){
  try { return jdbc.queryForObject(sql,Long.class); }
  catch(Exception e){return 0;}
 }
 @GetMapping("/students") String list(@RequestParam(required=false) String q,Model m){
  m.addAttribute("students",students.search(q));m.addAttribute("q",q==null?"":q);return "students";
 }
 @GetMapping("/students/new") String createForm(Model m){m.addAttribute("student",blank());m.addAttribute("editing",false);return "student-form";}
 @PostMapping("/students") String create(@RequestParam String rollNo,@RequestParam String fullName,
  @RequestParam String email,@RequestParam String department,@RequestParam int semester,
  @RequestParam(required=false) String phone,HttpSession session,Model m){
  try{
   validate(rollNo,fullName,email,department,semester);
   students.insert(new Student(null,rollNo.trim(),fullName.trim(),email.trim().toLowerCase(),
    department.trim(),semester,phone,"ACTIVE"));
   audit.log((String)session.getAttribute("user"),"CREATE","STUDENT",null,"Created "+rollNo);
   return "redirect:/students?created";
  }catch(DuplicateKeyException e){m.addAttribute("error","Roll number or email already exists.");}
   catch(IllegalArgumentException e){m.addAttribute("error",e.getMessage());}
  m.addAttribute("student",new Student(null,rollNo,fullName,email,department,semester,phone,"ACTIVE"));
  m.addAttribute("editing",false);return "student-form";
 }
 @GetMapping("/students/{id}/edit") String edit(@PathVariable long id,Model m){
  Student s=students.find(id);if(s==null)return "redirect:/students";
  m.addAttribute("student",s);m.addAttribute("editing",true);return "student-form";
 }
 @PostMapping("/students/{id}") String update(@PathVariable long id,@RequestParam String rollNo,
  @RequestParam String fullName,@RequestParam String email,@RequestParam String department,
  @RequestParam int semester,@RequestParam(required=false) String phone,@RequestParam String status,
  HttpSession session,Model m){
  try{
   validate(rollNo,fullName,email,department,semester);
   students.update(id,new Student(id,rollNo.trim(),fullName.trim(),email.trim().toLowerCase(),
    department.trim(),semester,phone,status));
   audit.log((String)session.getAttribute("user"),"UPDATE","STUDENT",id,"Updated "+rollNo);
   return "redirect:/students?updated";
  }catch(DuplicateKeyException e){m.addAttribute("error","Roll number or email already exists.");}
   catch(IllegalArgumentException e){m.addAttribute("error",e.getMessage());}
  m.addAttribute("student",new Student(id,rollNo,fullName,email,department,semester,phone,status));
  m.addAttribute("editing",true);return "student-form";
 }
 @PostMapping("/students/{id}/delete") String delete(@PathVariable long id,HttpSession session){
  students.delete(id);audit.log((String)session.getAttribute("user"),"DELETE","STUDENT",id,"Deleted student");return "redirect:/students?deleted";
 }
 private void validate(String r,String n,String e,String d,int sem){
  if(r==null||r.isBlank()||n==null||n.trim().length()<2||d==null||d.isBlank())throw new IllegalArgumentException("Please complete all required fields.");
  if(e==null||!e.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))throw new IllegalArgumentException("Enter a valid email address.");
  if(sem<1||sem>12)throw new IllegalArgumentException("Semester must be between 1 and 12.");
 }
 private Student blank(){return new Student(null,"","","","",1,"","ACTIVE");}
}
