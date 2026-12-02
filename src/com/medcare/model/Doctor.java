package com.medcare.model;

public class Doctor {
    private int id;
    private String name;
    private String specialization;
    private String qualification;
    private String phone;
    private String email;
    private double consultationFee;
    private String availableDays;
    private String status; // AVAILABLE, ON_LEAVE

    public Doctor() {}

    public Doctor(int id, String name, String specialization, String qualification, String phone, String email, double consultationFee, String availableDays, String status) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.qualification = qualification;
        this.phone = phone;
        this.email = email;
        this.consultationFee = consultationFee;
        this.availableDays = availableDays;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }

    public String getAvailableDays() { return availableDays; }
    public void setAvailableDays(String availableDays) { this.availableDays = availableDays; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return id + " - " + name + " (" + specialization + ")";
    }
}
