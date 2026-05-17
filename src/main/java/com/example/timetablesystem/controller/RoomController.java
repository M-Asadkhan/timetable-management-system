package com.example.timetablesystem.controller;

import com.example.timetablesystem.entity.Room;
import com.example.timetablesystem.entity.User;
import com.example.timetablesystem.repository.RoomRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    private User getUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    @GetMapping("/room")
    public String roomPage(HttpSession session, Model model) {

        User user = getUser(session);

        if (user == null) return "redirect:/login";
        if (!user.getRole().equals("ADMIN")) return "redirect:/dashboard";

        model.addAttribute("rooms", roomRepository.findAll());
        return "room";
    }

    @GetMapping("/room/edit/{id}")
    public String editRoom(@PathVariable Long id, HttpSession session, Model model) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Room room = roomRepository.findById(id).orElse(null);

        if (room == null) return "redirect:/room";

        model.addAttribute("room", room);
        return "edit-room";
    }

    @PostMapping("/room/save")
    public String saveRoom(@RequestParam String roomName,
                           @RequestParam int capacity,
                           HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Room r = new Room();
        r.setRoomName(roomName);
        r.setCapacity(capacity);

        roomRepository.save(r);

        return "redirect:/room";
    }

    @PostMapping("/room/update")
    public String updateRoom(@RequestParam Long id,
                             @RequestParam String roomName,
                             @RequestParam int capacity,
                             HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        Room room = roomRepository.findById(id).orElse(null);

        if (room != null) {
            room.setRoomName(roomName);
            room.setCapacity(capacity);
            roomRepository.save(room);
        }

        return "redirect:/room";
    }

    @GetMapping("/room/delete/{id}")
    public String deleteRoom(@PathVariable Long id,
                             HttpSession session) {

        User user = getUser(session);

        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        roomRepository.deleteById(id);

        return "redirect:/room";
    }
}