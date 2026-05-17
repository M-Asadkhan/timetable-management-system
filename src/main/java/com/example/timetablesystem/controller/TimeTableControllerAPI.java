package com.example.timetablesystem.controller;

import com.example.timetablesystem.entity.TimeTable;
import com.example.timetablesystem.repository.TimeTableRepository;
import com.example.timetablesystem.service.TimetableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetable")
public class TimeTableControllerAPI {

    @Autowired
    private TimeTableRepository timetableRepository;

    @Autowired
    private TimetableService timetableService;

    @PostMapping
    public TimeTable addTimetable(@RequestBody TimeTable timetable) {
        return timetableRepository.save(timetable);
    }

    @GetMapping
    public List<TimeTable> getAllTimetable() {
        return timetableRepository.findAll();
    }

    // 🔥 UPDATED GENERATE API
    @PostMapping("/generate")
    public String generateTimetable(
            @RequestParam Long departmentId,
            @RequestParam Integer semester
    ) {
        timetableService.generateTimetable(departmentId, semester);
        return "Timetable generated successfully!";
    }
}