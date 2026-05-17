package com.example.timetablesystem.service;

import com.example.timetablesystem.entity.*;
import com.example.timetablesystem.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class TimetableService {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private TimeTableRepository timetableRepository;

    private final String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    private final String[] slots = {"9-10", "10-11", "11-12", "12-1", "1-2"};

    public List<TimeTable> generateTimetable(Long departmentId, Integer semester) {

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        List<Subject> subjects =
                subjectRepository.findByDepartment_IdAndSemester(departmentId, semester);

        List<Teacher> teachers =
                teacherRepository.findByDepartment_Id(departmentId);

        List<Room> rooms = roomRepository.findAll();

        if (subjects.isEmpty() || teachers.isEmpty() || rooms.isEmpty()) {
            throw new RuntimeException("Missing data for selected department/semester");
        }

        // 🔥 delete only current semester timetable
        timetableRepository.deleteByDepartment_IdAndSemester(departmentId, semester);

        List<TimeTable> generatedList = new ArrayList<>();

        // 🔥 BALANCE MAPS (KEY FIX)
        Map<String, Integer> teacherLoad = new HashMap<>();
        Map<String, Integer> roomLoad = new HashMap<>();

        for (Teacher t : teachers) teacherLoad.put(t.getName(), 0);
        for (Room r : rooms) roomLoad.put(r.getRoomName(), 0);

        int subjectIndex = 0;

        for (String day : days) {
            for (String slot : slots) {

                Subject subject = subjects.get(subjectIndex % subjects.size());

                Teacher selectedTeacher = null;
                Room selectedRoom = null;

                // 🔥 FIND LEAST LOADED TEACHER
                int minTeacherLoad = Integer.MAX_VALUE;

                for (Teacher t : teachers) {

                    String key = t.getName() + "-" + day + "-" + slot;

                    boolean exists = timetableRepository
                            .existsByTeacherNameAndDayAndTimeSlot(t.getName(), day, slot);

                    if (!exists) {
                        int load = teacherLoad.get(t.getName());

                        if (load < minTeacherLoad) {
                            minTeacherLoad = load;
                            selectedTeacher = t;
                        }
                    }
                }

                if (selectedTeacher == null) continue;

                // 🔥 FIND LEAST LOADED ROOM
                int minRoomLoad = Integer.MAX_VALUE;

                for (Room r : rooms) {

                    boolean exists = timetableRepository
                            .existsByRoomNameAndDayAndTimeSlot(r.getRoomName(), day, slot);

                    if (!exists) {
                        int load = roomLoad.get(r.getRoomName());

                        if (load < minRoomLoad) {
                            minRoomLoad = load;
                            selectedRoom = r;
                        }
                    }
                }

                if (selectedRoom == null) continue;

                // 🔥 CREATE ENTRY
                TimeTable entry = new TimeTable();
                entry.setDay(day);
                entry.setTimeSlot(slot);
                entry.setSubjectName(subject.getName());
                entry.setTeacherName(selectedTeacher.getName());
                entry.setRoomName(selectedRoom.getRoomName());
                entry.setDepartment(department);
                entry.setSemester(semester);

                generatedList.add(entry);

                // 🔥 UPDATE LOADS (IMPORTANT)
                teacherLoad.put(selectedTeacher.getName(),
                        teacherLoad.get(selectedTeacher.getName()) + 1);

                roomLoad.put(selectedRoom.getRoomName(),
                        roomLoad.get(selectedRoom.getRoomName()) + 1);

                subjectIndex++;
            }
        }

        return timetableRepository.saveAll(generatedList);
    }
}