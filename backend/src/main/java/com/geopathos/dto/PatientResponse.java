
package com.geopathos.dto;

import java.time.Instant;

public class PatientResponse {

    private Long id;
    private String patientCode;
    private String fullName;
    private Integer age;
    private String sex;
    private Instant createdAt;

    public PatientResponse() {
    }

    public PatientResponse(
            Long id,
            String patientCode,
            String fullName,
            Integer age,
            String sex,
            Instant createdAt) {

        this.id = id;
        this.patientCode = patientCode;
        this.fullName = fullName;
        this.age = age;
        this.sex = sex;
        this.createdAt = createdAt;
    }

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
}
