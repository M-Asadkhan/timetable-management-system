package com.example.timetablesystem.repository;

import com.example.timetablesystem.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    // for dashboard count
    long countByDepartment_Id(Long departmentId);

    // for timetable filtering (THIS WAS MISSING)
    List<Teacher> findByDepartment_Id(Long departmentId);
}