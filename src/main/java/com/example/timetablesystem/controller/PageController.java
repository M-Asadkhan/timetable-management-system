package com.example.timetablesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // ================= MODULE PAGES =================

    @GetMapping("/teacher/form")
    public String teacherForm(HttpSession session) {

        if (session.getAttribute("departmentId") == null) {
            return "redirect:/";
        }

        return "teacher";
    }

    @GetMapping("/subject/form")
    public String subjectForm(HttpSession session) {

        if (session.getAttribute("departmentId") == null ||
                session.getAttribute("semester") == null) {
            return "redirect:/";
        }

        return "subject";
    }

    @GetMapping("/room/form")
    public String roomForm(HttpSession session) {

        if (session.getAttribute("departmentId") == null) {
            return "redirect:/";
        }

        return "room";
    }
}