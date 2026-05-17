package com.example.timetablesystem.controller;

import com.example.timetablesystem.entity.Department;
import com.example.timetablesystem.entity.User;
import com.example.timetablesystem.repository.DepartmentRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DepartmentPageController {

    @Autowired
    private DepartmentRepository departmentRepository;

    // ================= SECURITY =================
    private User getUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    // ================= SHOW PAGE =================
    @GetMapping("/department")
    public String departmentPage(HttpSession session, Model model) {

        User user = getUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (!user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        model.addAttribute("departments", departmentRepository.findAll());
        return "department";
    }

    // ================= SAVE =================
    @PostMapping("/department/save")
    public String saveDepartment(@RequestParam String name,
                                 HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        name = name != null ? name.trim() : "";

        if (name.isEmpty()) {
            return "redirect:/department?error=empty";
        }

        Department d = new Department();
        d.setName(name);
        departmentRepository.save(d);

        return "redirect:/department";
    }

    // ================= DELETE =================
    @GetMapping("/department/delete/{id}")
    public String deleteDepartment(@PathVariable Long id,
                                   HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        departmentRepository.deleteById(id);
        return "redirect:/department";
    }

    // ================= EDIT PAGE =================
    @GetMapping("/department/edit/{id}")
    public String editDepartment(@PathVariable Long id,
                                 HttpSession session,
                                 Model model) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Department d = departmentRepository.findById(id).orElse(null);
        model.addAttribute("department", d);

        return "edit-department";
    }

    // ================= UPDATE =================
    @PostMapping("/department/update")
    public String updateDepartment(@RequestParam Long id,
                                   @RequestParam String name,
                                   HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Department d = departmentRepository.findById(id).orElse(null);

        if (d != null) {
            d.setName(name);
            departmentRepository.save(d);
        }

        return "redirect:/department";
    }
}