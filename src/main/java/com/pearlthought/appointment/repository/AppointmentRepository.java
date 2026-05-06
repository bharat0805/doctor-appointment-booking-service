package com.pearlthought.appointment.repository;

import com.pearlthought.appointment.domain.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    // This helper method will be crucial for our 3-day availability search logic later
    List<Appointment> findByDoctorIdAndAppointmentDate(UUID doctorId, LocalDate date);
    // Add this to AppointmentRepository.java
    boolean existsByDoctorIdAndAppointmentDateAndStartTime(UUID doctorId, LocalDate date, LocalTime startTime);
}
