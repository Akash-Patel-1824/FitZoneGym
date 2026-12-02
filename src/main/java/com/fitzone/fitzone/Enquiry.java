package com.fitzone.fitzone;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "enquiries")
public class Enquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String phone;
    private String email;
    private String interestedPlan;
    private String trainingType;

    @Column(length = 1000)
    private String message;

    private String status;

    private LocalDateTime enquiryDate;

    public Enquiry() {
    }

    @PrePersist
    public void beforeSave() {
        if (status == null || status.isBlank()) {
            status = "PENDING";
        }

        if (enquiryDate == null) {
            enquiryDate = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getInterestedPlan() {
        return interestedPlan;
    }

    public void setInterestedPlan(String interestedPlan) {
        this.interestedPlan = interestedPlan;
    }

    public String getTrainingType() {
        return trainingType;
    }

    public void setTrainingType(String trainingType) {
        this.trainingType = trainingType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getEnquiryDate() {
        return enquiryDate;
    }
}