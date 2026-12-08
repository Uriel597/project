package com.example.survey.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.survey.controller.LoginController;
import com.example.survey.entity.LaptopLoan;
import com.example.survey.entity.Student;
import com.example.survey.form.LaptopLoanForm;
import com.example.survey.service.LaptopLoanService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/laptop-loans")
@RequiredArgsConstructor
public class LaptopLoanApiController {

    private final LaptopLoanService laptopLoanService;

    @GetMapping
    public List<LaptopLoan> getLoans(
            @RequestParam(required = false) String status,
            HttpSession session
    ) {
        Student loginStudent = (Student) session.getAttribute(LoginController.SESSION_LOGIN_STUDENT);
        String className = loginStudent == null ? null : loginStudent.getClassName();
        return laptopLoanService.findLoans(status, className);
    }

    @PostMapping
    public ResponseEntity<?> createLoan(
            @Valid @RequestBody LaptopLoanForm form,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();
            return ResponseEntity.badRequest().body(Map.of("message", message));
        }

        try {
            LaptopLoan saved = laptopLoanService.createLoan(form);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<?> returnLoan(@PathVariable Integer id) {
        try {
            LaptopLoan saved = laptopLoanService.returnLoan(id);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }
}
