package com.example.timetablesystem.controller;

import com.example.timetablesystem.repository.*;
import com.example.timetablesystem.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private RoomRepository roomRepository;

    // ================= ROOT ENTRY =================
    @GetMapping("/")
    public String home(HttpSession session) {

        User user = (User) session.getAttribute("user");

        // 🔴 FORCE LOGIN FIRST
        if (user == null) {
            return "redirect:/login";
        }

        return "redirect:/dashboard";
    }

    // ================= SET CONTEXT =================
    @PostMapping("/set-context")
    public String setContext(@RequestParam Long departmentId,
                             @RequestParam Integer semester,
                             HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        session.setAttribute("departmentId", departmentId);
        session.setAttribute("semester", semester);

        return "redirect:/dashboard";
    }

    // ================= DASHBOARD =================
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        User user = (User) session.getAttribute("user");

        // 🔴 LOGIN CHECK FIRST
        if (user == null) {
            return "redirect:/login";
        }

        Long departmentId = (Long) session.getAttribute("departmentId");
        Integer semester = (Integer) session.getAttribute("semester");

        // 🔴 IF CONTEXT NOT SET → SHOW SELECTION PAGE
        if (departmentId == null || semester == null) {

            model.addAttribute("departments", departmentRepository.findAll());
            model.addAttribute("semesters", List.of(1,2,3,4,5,6,7,8));

            return "index";
        }

        // ================= DATA =================
        long teacherCount =
                teacherRepository.countByDepartment_Id(departmentId);

        long subjectCount =
                subjectRepository.countByDepartment_IdAndSemester(departmentId, semester);

        long roomCount = roomRepository.count(); // ✅ FIXED

        long departmentCount =
                departmentRepository.count();

        String departmentName = departmentRepository.findById(departmentId)
                .map(d -> d.getName())
                .orElse("Unknown");

        model.addAttribute("departmentId", departmentId);
        model.addAttribute("semester", semester);
        model.addAttribute("departmentName", departmentName);

        model.addAttribute("teacherCount", teacherCount);
        model.addAttribute("subjectCount", subjectCount);
        model.addAttribute("roomCount", roomCount);
        model.addAttribute("departmentCount", departmentCount);

        model.addAttribute("role", user.getRole());

        return "dashboard";
    }

    // ================= LOGOUT =================
    @GetMapping("/logout-context")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}