package com.example.survey.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.survey.entity.Student;
import com.example.survey.form.LoginForm;
import com.example.survey.repository.StudentRepository;

class LoginServiceTest {

    private StudentRepository studentRepository;
    private LoginService loginService;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        loginService = new LoginService(studentRepository);

        Student student = new Student(2510001, "山田太郎", "1A", 1, "N-01", false, false, 0, 0);
        when(studentRepository.findByClassNameAndNameAndGraduatedFlagFalse("1A", "山田太郎"))
                .thenReturn(List.of(student));
        when(studentRepository.findDistinctClassNameByGraduatedFlagFalseOrderByClassNameAsc())
                .thenReturn(List.of("1A", "1B", "2A"));
        when(studentRepository.findByClassNameAndGraduatedFlagFalseOrderByAttendanceNoAsc("1A"))
                .thenReturn(List.of(student));
    }

    private LoginForm validForm() {
        LoginForm form = new LoginForm();
        form.setClassName("1A");
        form.setName("山田太郎");
        return form;
    }

    @Test
    void logsInWithClassNameAndName() {
        Student student = loginService.login(validForm());

        assertEquals(2510001, student.getStudentId());
        assertEquals("山田太郎", student.getName());
        assertEquals("1A", student.getClassName());
    }

    @Test
    void rejectsUnknownStudent() {
        LoginForm form = validForm();
        form.setName("存在しない生徒");
        when(studentRepository.findByClassNameAndNameAndGraduatedFlagFalse("1A", "存在しない生徒"))
                .thenReturn(List.of());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> loginService.login(form));

        assertEquals("該当する生徒が見つかりません。クラスと名前を確認してください。", ex.getMessage());
    }

    @Test
    void rejectsDuplicateStudents() {
        LoginForm form = validForm();
        when(studentRepository.findByClassNameAndNameAndGraduatedFlagFalse("1A", "山田太郎"))
                .thenReturn(List.of(
                        new Student(2510001, "山田太郎", "1A", 1, "N-01", false, false, 0, 0),
                        new Student(2510002, "山田太郎", "1A", 2, "N-02", false, false, 0, 0)
                ));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> loginService.login(form));

        assertEquals("該当する生徒が複数見つかりました。クラスと名前を確認してください。", ex.getMessage());
    }

    @Test
    void findsClassNames() {
        assertEquals(List.of("1A", "1B", "2A"), loginService.findClassNames());
    }

    @Test
    void findsStudentsByClassName() {
        List<Student> students = loginService.findStudentsByClassName("1A");

        assertEquals(1, students.size());
        assertEquals("山田太郎", students.get(0).getName());
    }
}
