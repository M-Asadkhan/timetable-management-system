package com.example.timetablesystem.controller;

import com.example.timetablesystem.entity.TimeTable;
import com.example.timetablesystem.repository.TimeTableRepository;
import com.example.timetablesystem.service.TimetableService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class TimeTableControllerUI {

    @Autowired
    private TimeTableRepository timetableRepository;

    @Autowired
    private TimetableService timetableService;

    // ---------------- VIEW (FIXED) ----------------
    @GetMapping("/timetable")
    public String showTimetable(HttpSession session, Model model) {

        Long departmentId = (Long) session.getAttribute("departmentId");
        Integer semester = (Integer) session.getAttribute("semester");

        if (departmentId == null || semester == null) {
            model.addAttribute("message", "Please select Department & Semester first!");
            return "timetable";
        }

        // 🔥 FIX: FILTER BY BOTH DEPARTMENT + SEMESTER
        List<TimeTable> all =
                timetableRepository.findByDepartment_IdAndSemester(departmentId, semester);

        Map<String, List<TimeTable>> grouped = new LinkedHashMap<>();

        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

        for (String day : days) {

            List<TimeTable> list = new ArrayList<>();

            for (TimeTable t : all) {
                if (t.getDay() != null &&
                        t.getDay().equalsIgnoreCase(day)) {
                    list.add(t);
                }
            }

            grouped.put(day, list);
        }

        model.addAttribute("timetableGrouped", grouped);
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("selectedDepartment", departmentId);

        return "timetable";
    }

    // ---------------- GENERATE ----------------
    @PostMapping("/generate-timetable")
    public String generateTimetableRedirect(
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {

        Long departmentId = (Long) session.getAttribute("departmentId");
        Integer semester = (Integer) session.getAttribute("semester");

        if (departmentId == null || semester == null) {
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Please select Department & Semester first!"
            );
            return "redirect:/";
        }

        timetableService.generateTimetable(departmentId, semester);

        redirectAttributes.addFlashAttribute(
                "message",
                "Timetable Generated Successfully!"
        );

        return "redirect:/timetable";
    }
}