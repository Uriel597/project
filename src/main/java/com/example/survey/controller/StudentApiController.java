package com.example.survey.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.survey.entity.Student;
import com.example.survey.service.LaptopLoanService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentApiController {

    private final LaptopLoanService laptopLoanService;

    @GetMapping
    public List<Student> getStudents() {
        return laptopLoanService.findEnrolledStudents();
    }
}
