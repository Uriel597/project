package com.example.survey.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "student")
public class student {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(nullable = false, length=50)
	private Integer studentID;
	
	@Column(nullable = false)
	private String name;
	
	@Column(nullable = false, length=2)
	private String studentClass;
	
	@Column(nullable = false, length=2)
	private Integer seatNo;
	
	private String laptopNo;
	
	private boolean alumni;
	
	private boolean pcFlag;
	
	private Integer late;
	
	private Integer absent;
}
