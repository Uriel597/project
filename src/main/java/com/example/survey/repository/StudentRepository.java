package com.example.survey.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.survey.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    List<Student> findByGraduatedFlagFalseOrderByClassNameAscAttendanceNoAsc();

    List<Student> findByClassNameAndAttendanceNoAndName(String className, Integer attendanceNo, String name);
}
