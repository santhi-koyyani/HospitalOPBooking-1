package com.example;

import java.time.LocalDate;

public class Appointment {
    private final int token;
    private final String patientName;
    private final String phone;
    private final String department;
    private final String doctor;
    private final LocalDate visitDate;
    private final String slot;

    public Appointment(int token, String patientName, String phone, String department,
                       String doctor, LocalDate visitDate, String slot) {
        this.token = token;
        this.patientName = patientName;
        this.phone = phone;
        this.department = department;
        this.doctor = doctor;
        this.visitDate = visitDate;
        this.slot = slot;
    }
    public int getToken() { return token; }
    public String getPatientName() { return patientName; }
    public String getPhone() { return phone; }
    public String getDepartment() { return department; }
    public String getDoctor() { return doctor; }
    public LocalDate getVisitDate() { return visitDate; }
    public String getSlot() { return slot; }
}
