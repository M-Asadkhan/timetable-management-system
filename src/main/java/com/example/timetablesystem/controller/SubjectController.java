package com.example.timetablesystem.controller;

import jakarta.servlet.http.HttpSession;
import com.example.timetablesystem.entity.Department;
import com.example.timetablesystem.entity.Subject;
import com.example.timetablesystem.entity.User;
import com.example.timetablesystem.repository.DepartmentRepository;
import com.example.timetablesystem.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/subject")
public class SubjectController {

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    // ================= SECURITY METHOD =================
    private User getUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    // ================= SUBJECT PAGE =================
    @GetMapping
    public String subjectPage(HttpSession session, Model model) {

        User user = getUser(session);

        // 🔴 LOGIN CHECK
        if (user == null) {
            return "redirect:/login";
        }

        // 🔴 ROLE CHECK (ONLY ADMIN ALLOWED)
        if (!user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Long departmentId = (Long) session.getAttribute("departmentId");
        Integer semester = (Integer) session.getAttribute("semester");

        List<Subject> subjects;

        if (departmentId != null && semester != null) {
            subjects = subjectRepository
                    .findByDepartment_IdAndSemester(departmentId, semester);
        }
        else if (departmentId != null) {
            subjects = subjectRepository.findByDepartment_Id(departmentId);
        }
        else {
            subjects = subjectRepository.findAll();
        }

        model.addAttribute("subjects", subjects);
        model.addAttribute("departments", departmentRepository.findAll());

        model.addAttribute("selectedDepartment", departmentId);
        model.addAttribute("selectedSemester", semester);

        return "subject";
    }

    // ================= SAVE SUBJECT =================
    @PostMapping("/save")
    public String saveSubject(@RequestParam String name,
                              @RequestParam int creditHours,
                              @RequestParam Integer semester,
                              @RequestParam Long departmentId,
                              HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        boolean exists = subjectRepository
                .findByDepartment_IdAndSemester(departmentId, semester)
                .stream()
                .anyMatch(s -> s.getName().equalsIgnoreCase(name));

        if (!exists) {
            Subject s = new Subject();
            s.setName(name);
            s.setCreditHours(creditHours);
            s.setSemester(semester);
            s.setDepartment(dept);

            subjectRepository.save(s);
        }

        session.setAttribute("departmentId", departmentId);
        session.setAttribute("semester", semester);

        return "redirect:/subject";
    }

    // ================= DELETE SUBJECT =================
    @GetMapping("/delete/{id}")
    public String deleteSubject(@PathVariable Long id, HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        subjectRepository.deleteById(id);

        return "redirect:/subject";
    }
}