package com.example.timetablesystem.controller;

import jakarta.servlet.http.HttpSession;
import com.example.timetablesystem.entity.Department;
import com.example.timetablesystem.entity.Teacher;
import com.example.timetablesystem.entity.User;
import com.example.timetablesystem.repository.DepartmentRepository;
import com.example.timetablesystem.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TeacherController {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    // ================= SECURITY =================
    private User getUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    // ================= LIST =================
    @GetMapping("/teacher")
    public String teacherPage(HttpSession session, Model model) {

        User user = getUser(session);

        if (user == null) return "redirect:/login";
        if (!user.getRole().equals("ADMIN")) return "redirect:/dashboard";

        Long departmentId = (Long) session.getAttribute("departmentId");

        List<Teacher> teachers = (departmentId != null)
                ? teacherRepository.findByDepartment_Id(departmentId)
                : teacherRepository.findAll();

        model.addAttribute("teachers", teachers);
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("selectedDepartment", departmentId);

        return "teacher";
    }

    // ================= SAVE =================
    @PostMapping("/teacher/save")
    public String saveTeacher(@RequestParam String name,
                              @RequestParam String email,
                              @RequestParam Long departmentId,
                              HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        Teacher t = new Teacher();
        t.setName(name);
        t.setEmail(email);
        t.setDepartment(dept);

        teacherRepository.save(t);

        session.setAttribute("departmentId", departmentId);

        return "redirect:/teacher";
    }

    // ================= EDIT PAGE (FIXED - SINGLE MAPPING) =================
    @GetMapping("/teacher/edit/{id}")
    public String editTeacher(@PathVariable Long id,
                              Model model,
                              HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        model.addAttribute("teacher", teacher);
        model.addAttribute("departments", departmentRepository.findAll());

        return "teacher-edit";
    }

    // ================= UPDATE =================
    @PostMapping("/teacher/update")
    public String updateTeacher(@RequestParam Long id,
                                @RequestParam String name,
                                @RequestParam String email,
                                HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        teacher.setName(name);
        teacher.setEmail(email);

        teacherRepository.save(teacher);

        return "redirect:/teacher";
    }

    // ================= DELETE =================
    @GetMapping("/teacher/delete/{id}")
    public String deleteTeacher(@PathVariable Long id, HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        teacherRepository.deleteById(id);

        return "redirect:/teacher";
    }
}