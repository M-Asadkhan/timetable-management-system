package com.example.timetablesystem.controller;

import com.example.timetablesystem.entity.User;
import com.example.timetablesystem.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session) {

        User user = userRepository.findByUsernameAndPassword(username, password);

        if (user == null) {
            return "login";
        }

        session.setAttribute("user", user);
        session.setAttribute("role", user.getRole());

        // IMPORTANT: send ALL users to index (not dashboard)
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}