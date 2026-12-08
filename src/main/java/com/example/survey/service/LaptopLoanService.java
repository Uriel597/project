package com.example.survey.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.survey.entity.LaptopLoan;
import com.example.survey.entity.Student;
import com.example.survey.form.LaptopLoanForm;
import com.example.survey.repository.LaptopLoanRepository;
import com.example.survey.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LaptopLoanService {

    private static final int MAX_LOAN_MONTHS = 2;

    private final StudentRepository studentRepository;
    private final LaptopLoanRepository laptopLoanRepository;

    public List<Student> findEnrolledStudents() {
        return studentRepository.findByGraduatedFlagFalseOrderByClassNameAscAttendanceNoAsc();
    }

    public List<LaptopLoan> findLoans(String status, String className) {
        if (className == null || className.isBlank()) {
            return List.of();
        }

        String trimmedClassName = className.trim();

        if ("active".equalsIgnoreCase(status)) {
            return laptopLoanRepository.findActiveByStudentClassName(trimmedClassName);
        }
        return laptopLoanRepository.findByStudentClassName(trimmedClassName);
    }

    @Transactional
    public LaptopLoan createLoan(LaptopLoanForm form) {
        validateLoanPeriod(form);

        Student student = findStudent(form);

        String laptopNo = form.getLaptopNo().trim();

        if (!laptopLoanRepository.findByStudentIdAndReturnedDateIsNull(student.getStudentId()).isEmpty()) {
            throw new IllegalArgumentException("この生徒は既にパソコンを借りています。先に返却してください。");
        }

        if (!laptopLoanRepository.findByLaptopNoAndReturnedDateIsNull(laptopNo).isEmpty()) {
            throw new IllegalArgumentException("このパソコンは現在貸出中です。");
        }

        LaptopLoan loan = new LaptopLoan();
        loan.setStudentId(student.getStudentId());
        loan.setLaptopNo(laptopNo);
        loan.setLoanDate(form.getLoanDate().atStartOfDay());
        loan.setDueDate(form.getReturnDate());
        loan.setReason(form.getReason() == null ? null : form.getReason().trim());
        LaptopLoan saved = laptopLoanRepository.save(loan);

        student.setPcFlag(true);
        student.setLaptopNo(laptopNo);
        studentRepository.save(student);

        return saved;
    }

    @Transactional
    public LaptopLoan returnLoan(Integer loanId) {
        LaptopLoan loan = laptopLoanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("対象の貸出記録が見つかりません。"));

        if (!loan.isActive()) {
            throw new IllegalArgumentException("この貸出記録は返却済みです。");
        }

        loan.setReturnedDate(LocalDateTime.now());
        LaptopLoan saved = laptopLoanRepository.save(loan);

        studentRepository.findById(loan.getStudentId()).ifPresent(student -> {
            student.setPcFlag(false);
            studentRepository.save(student);
        });

        return saved;
    }

    private void validateLoanPeriod(LaptopLoanForm form) {
        if (form.getLoanDate() == null) {
            throw new IllegalArgumentException("貸出日を入力してください。");
        }
        if (form.getReturnDate() == null) {
            throw new IllegalArgumentException("返却日を入力してください。");
        }
        if (!form.getReturnDate().isAfter(form.getLoanDate())) {
            throw new IllegalArgumentException("返却日は貸出日より後の日付を指定してください。");
        }
        if (form.getReturnDate().isAfter(form.getLoanDate().plusMonths(MAX_LOAN_MONTHS))) {
            throw new IllegalArgumentException("返却日は貸出日から2か月以内の日付を指定してください。");
        }
    }

    private Student findStudent(LaptopLoanForm form) {
        String className = form.getClassName().trim();
        String name = form.getName().trim();

        List<Student> matches = studentRepository.findByClassNameAndAttendanceNoAndName(
                className,
                form.getAttendanceNo(),
                name
        );

        if (matches.isEmpty()) {
            throw new IllegalArgumentException("該当する生徒が見つかりません。クラス・出席番号・名前を確認してください。");
        }
        if (matches.size() > 1) {
            throw new IllegalArgumentException("該当する生徒が複数見つかりました。クラス・出席番号・名前を確認してください。");
        }

        Student student = matches.get(0);
        if (Boolean.TRUE.equals(student.getGraduatedFlag())) {
            throw new IllegalArgumentException("既に卒業した生徒です。");
        }
        return student;
    }
}
