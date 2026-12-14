
package com.geopathos.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String patientCode;

    @Column(nullable = false, length = 120)
    private String fullName;

    private Integer age;

    private String sex;

    private Instant createdAt = Instant.now();

    // Default constructor required by JPA
    public Patient() {
    }


    // Parameterized constructor
    public Patient(String patientCode, String fullName,
                   Integer age, String sex) {
        this.patientCode = patientCode;
        this.fullName = fullName;
        this.age = age;
        this.sex = sex;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getPatientCode() {
        return patientCode;
    }

    public String getFullName() {
        return fullName;
    }

    public Integer getAge() {
        return age;
    }

    public String getSex() {
        return sex;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setPatientCode(String patientCode) {
        this.patientCode = patientCode;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }
}
