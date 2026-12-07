package com.example.survey.bootstrap;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.example.survey.entity.Student;
import com.example.survey.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

/**
 * Inserts sample students when the student table is empty, so that the
 * laptop loan screen can be used right after the first application start.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final StudentRepository studentRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (studentRepository.count() > 0) {
            return;
        }

        saveStudent("山田太郎", "1A", 1, "N-01");
        saveStudent("鈴木美咲", "1A", 2, "N-02");
        saveStudent("田中翔太", "1B", 1, "N-03");
        saveStudent("高橋葵", "2A", 1, "N-04");
        saveStudent("伊藤大輔", "2A", 2, "N-05");
        saveStudent("渡辺結衣", "2B", 1, "N-06");
        saveStudent("山本蓮", "3A", 1, "N-07");
        saveStudent("中村さくら", "3B", 2, "N-08");
    }

    private void saveStudent(String name, String className, int attendanceNo, String laptopNo) {
        Student student = new Student();
        student.setName(name);
        student.setClassName(className);
        student.setAttendanceNo(attendanceNo);
        student.setLaptopNo(laptopNo);
        student.setGraduatedFlag(false);
        student.setPcFlag(false);
        student.setLate(0);
        student.setAbsent(0);
        studentRepository.save(student);
    }
}
