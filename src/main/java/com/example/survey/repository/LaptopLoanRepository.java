package com.example.survey.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.survey.entity.LaptopLoan;

public interface LaptopLoanRepository extends JpaRepository<LaptopLoan, Integer> {

    List<LaptopLoan> findByStudentIdAndReturnedDateIsNull(Integer studentId);

    List<LaptopLoan> findByLaptopNoAndReturnedDateIsNull(String laptopNo);

    List<LaptopLoan> findByReturnedDateIsNullOrderByLoanDateDesc();

    List<LaptopLoan> findAllByOrderByLoanDateDesc();

    @Query("""
            SELECT l FROM LaptopLoan l
            WHERE l.returnedDate IS NULL
              AND l.studentId IN (SELECT s.studentId FROM Student s WHERE s.className = :className)
            ORDER BY l.loanDate DESC
            """)
    List<LaptopLoan> findActiveByStudentClassName(@Param("className") String className);

    @Query("""
            SELECT l FROM LaptopLoan l
            WHERE l.studentId IN (SELECT s.studentId FROM Student s WHERE s.className = :className)
            ORDER BY l.loanDate DESC
            """)
    List<LaptopLoan> findByStudentClassName(@Param("className") String className);

    List<LaptopLoan> findByLoanDateLessThanEqualAndDueDateGreaterThanEqualOrderByLoanDateAsc(
            LocalDate fromDate,
            LocalDate toDate
    );
}
