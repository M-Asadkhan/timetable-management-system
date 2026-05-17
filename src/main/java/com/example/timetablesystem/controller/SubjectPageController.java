package com.example.timetablesystem.controller;

import com.example.timetablesystem.entity.Department;
import com.example.timetablesystem.entity.Subject;
import com.example.timetablesystem.repository.DepartmentRepository;
import com.example.timetablesystem.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/subject-page")
public class SubjectPageController {

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    // ================= SHOW PAGE =================
    @GetMapping
    public String subjectPage(Model model) {

        model.addAttribute("subjects", subjectRepository.findAll());
        model.addAttribute("departments", departmentRepository.findAll());

        return "subject";
    }

    // ================= SAVE SUBJECT =================
    @PostMapping("/save")
    public String saveSubject(@RequestParam String name,
                              @RequestParam int creditHours,
                              @RequestParam Integer semester,
                              @RequestParam Long departmentId) {

        Department dept = departmentRepository.findById(departmentId)
                .orElse(null);

        Subject subject = new Subject();
        subject.setName(name);
        subject.setCreditHours(creditHours);
        subject.setSemester(semester);
        subject.setDepartment(dept);

        subjectRepository.save(subject);

        return "redirect:/subject-page";
    }

    // ================= DELETE SUBJECT =================
    @GetMapping("/delete/{id}")
    public String deleteSubject(@PathVariable Long id) {

        subjectRepository.deleteById(id);

        return "redirect:/subject-page";
    }

    // ================= EDIT PAGE =================
    @GetMapping("/edit/{id}")
    public String editSubject(@PathVariable Long id, Model model) {

        Subject subject = subjectRepository.findById(id).orElse(null);

        model.addAttribute("subject", subject);
        model.addAttribute("departments", departmentRepository.findAll());

        return "edit-subject";
    }

    // ================= UPDATE SUBJECT =================
    @PostMapping("/update")
    public String updateSubject(@RequestParam Long id,
                                @RequestParam String name,
                                @RequestParam int creditHours,
                                @RequestParam Integer semester,
                                @RequestParam Long departmentId) {

        Subject subject = subjectRepository.findById(id).orElse(null);
        Department dept = departmentRepository.findById(departmentId).orElse(null);

        if (subject != null) {
            subject.setName(name);
            subject.setCreditHours(creditHours);
            subject.setSemester(semester);
            subject.setDepartment(dept);

            subjectRepository.save(subject);
        }

        return "redirect:/subject-page";
    }
}