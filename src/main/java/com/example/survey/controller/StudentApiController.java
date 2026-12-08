package com.example.survey.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.survey.entity.Student;
import com.example.survey.service.LaptopLoanService;
import com.example.survey.service.LoginService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentApiController {

    private final LaptopLoanService laptopLoanService;
    private final LoginService loginService;

    @GetMapping
    public List<Student> getStudents(@RequestParam(required = false) String className) {
        if (className != null && !className.isBlank()) {
            return loginService.findStudentsByClassName(className);
        }
        return laptopLoanService.findEnrolledStudents();
    }
}
