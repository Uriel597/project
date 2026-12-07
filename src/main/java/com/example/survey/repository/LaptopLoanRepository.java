package com.example.survey.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.survey.entity.LaptopLoan;

public interface LaptopLoanRepository extends JpaRepository<LaptopLoan, Integer> {

    List<LaptopLoan> findByStudentIdAndReturnedDateIsNull(Integer studentId);

    List<LaptopLoan> findByLaptopNoAndReturnedDateIsNull(String laptopNo);

    List<LaptopLoan> findByReturnedDateIsNullOrderByLoanDateDesc();

    List<LaptopLoan> findAllByOrderByLoanDateDesc();

    List<LaptopLoan> findByLoanDateLessThanEqualAndDueDateGreaterThanEqualOrderByLoanDateAsc(
            LocalDate fromDate,
            LocalDate toDate
    );
}
