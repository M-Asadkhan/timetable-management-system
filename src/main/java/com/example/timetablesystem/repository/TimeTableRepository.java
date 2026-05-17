package com.example.timetablesystem.repository;

import com.example.timetablesystem.entity.TimeTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface TimeTableRepository extends JpaRepository<TimeTable, Long> {

    List<TimeTable> findAllByOrderByDayAscTimeSlotAsc();

    List<TimeTable> findByDepartment_IdAndSemester(Long departmentId, Integer semester);

    boolean existsByTeacherNameAndDayAndTimeSlot(
            String teacherName,
            String day,
            String timeSlot
    );

    boolean existsByRoomNameAndDayAndTimeSlot(
            String roomName,
            String day,
            String timeSlot
    );

    // ✅ FIXED SAFE DELETE
    @Transactional
    @Modifying
    void deleteByDepartment_IdAndSemester(Long departmentId, Integer semester);
}