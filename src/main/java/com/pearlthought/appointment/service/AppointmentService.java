package com.pearlthought.appointment.service;

import com.pearlthought.appointment.domain.Appointment;
import com.pearlthought.appointment.domain.Doctor;
import com.pearlthought.appointment.dto.AppointmentRequestDTO;
import com.pearlthought.appointment.repository.AppointmentRepository;
import com.pearlthought.appointment.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    @Transactional
    public Appointment bookAppointment(AppointmentRequestDTO request) {
        // 1. Fetch Doctor using the correct Getter
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // 2. Check if the slot is already booked
        boolean isBooked = appointmentRepository.existsByDoctorIdAndAppointmentDateAndStartTime(
                doctor.getId(),
                request.getAppointmentDate(),
                request.getStartTime()
        );

        if (isBooked) {
            throw new RuntimeException("This slot has already been booked. Please choose another.");
        }

        // 3. Calculate Token Number mathematically based on start time
        long minutesFromStart = Duration.between(doctor.getStartTime(), request.getStartTime()).toMinutes();
        int tokenNumber = (int) (minutesFromStart / doctor.getSlotDuration()) + 1;

        // 4. Build and Save the Appointment
        Appointment appointment = Appointment.builder()
                .doctor(doctor)
                .patientName(request.getPatientName())
                .patientPhoneNumber(request.getPatientPhoneNumber())
                .reasonForVisit(request.getReasonForVisit())
                .appointmentDate(request.getAppointmentDate())
                .startTime(request.getStartTime())
                .tokenNumber(tokenNumber)
                .build();

        return appointmentRepository.save(appointment);
    }
}
