package com.example.survey.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "student")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Integer studentId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "student_class", nullable = false, length = 2)
    private String className;

    @Column(name = "seat_no", nullable = false)
    private Integer attendanceNo;

    @Column(name = "laptop_no", length = 255)
    private String laptopNo;

    @Column(name = "alumni", nullable = false)
    private Boolean graduatedFlag;

    @Column(name = "pc_flag", nullable = false)
    private Boolean pcFlag;

    @Column
    private Integer late;

    @Column
    private Integer absent;
}
