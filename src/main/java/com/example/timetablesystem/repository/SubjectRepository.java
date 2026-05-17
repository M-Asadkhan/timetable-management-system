package com.example.timetablesystem.repository;

import com.example.timetablesystem.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    long countByDepartment_IdAndSemester(Long departmentId, Integer semester);

    List<Subject> findByDepartment_IdAndSemester(Long departmentId, Integer semester);

    // ✅ ADD THIS (FIX ERROR)
    List<Subject> findByDepartment_Id(Long departmentId);
}