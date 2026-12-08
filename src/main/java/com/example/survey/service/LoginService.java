package com.example.survey.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.survey.entity.Student;
import com.example.survey.form.LoginForm;
import com.example.survey.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoginService {

    private final StudentRepository studentRepository;

    public List<String> findClassNames() {
        return studentRepository.findDistinctClassNameByGraduatedFlagFalseOrderByClassNameAsc();
    }

    public List<Student> findStudentsByClassName(String className) {
        return studentRepository.findByClassNameAndGraduatedFlagFalseOrderByAttendanceNoAsc(className.trim());
    }

    public Student login(LoginForm form) {
        String className = form.getClassName().trim();
        String name = form.getName().trim();

        List<Student> matches = studentRepository.findByClassNameAndNameAndGraduatedFlagFalse(className, name);

        if (matches.isEmpty()) {
            throw new IllegalArgumentException("該当する生徒が見つかりません。クラスと名前を確認してください。");
        }
        if (matches.size() > 1) {
            throw new IllegalArgumentException("該当する生徒が複数見つかりました。クラスと名前を確認してください。");
        }

        return matches.get(0);
    }
}
