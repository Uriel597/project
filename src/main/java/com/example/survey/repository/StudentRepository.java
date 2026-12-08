package com.example.survey.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.survey.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    List<Student> findByGraduatedFlagFalseOrderByClassNameAscAttendanceNoAsc();

    List<Student> findByClassNameAndAttendanceNoAndName(String className, Integer attendanceNo, String name);

    @Query("SELECT DISTINCT s.className FROM Student s WHERE s.graduatedFlag = false ORDER BY s.className")
    List<String> findDistinctClassNameByGraduatedFlagFalseOrderByClassNameAsc();

    List<Student> findByClassNameAndGraduatedFlagFalseOrderByAttendanceNoAsc(String className);

    List<Student> findByClassNameAndNameAndGraduatedFlagFalse(String className, String name);
}
