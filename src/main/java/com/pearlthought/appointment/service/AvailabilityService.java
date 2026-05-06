package com.pearlthought.appointment.service;

import com.pearlthought.appointment.domain.Appointment;
import com.pearlthought.appointment.domain.Doctor;
import com.pearlthought.appointment.dto.AvailableSlotDTO;
import com.pearlthought.appointment.repository.AppointmentRepository;
import com.pearlthought.appointment.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public List<AvailableSlotDTO> getNextAvailableSlots(UUID doctorId, LocalDate startDate) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        List<AvailableSlotDTO> allAvailableSlots = new ArrayList<>();
        LocalDate currentDate = startDate;
        int daysFound = 0;

        // FIX: Loop until we have found 3 valid working days
        while (daysFound < 3) {
            if (isDoctorWorkingOn(doctor, currentDate)) {
                List<AvailableSlotDTO> daySlots = calculateSlotsForDay(doctor, currentDate);

                // If the day has slots (even if some are booked), we count it as a "found day"
                if (!daySlots.isEmpty()) {
                    allAvailableSlots.addAll(daySlots);
                    daysFound++;
                }
            }
            currentDate = currentDate.plusDays(1);

            // Safety break to prevent infinite loops if doctor has no working days
            if (currentDate.isAfter(startDate.plusMonths(1))) break;
        }

        return allAvailableSlots;
    }

    private boolean isDoctorWorkingOn(Doctor doctor, LocalDate date) {
        return doctor.getAvailableDays().contains(date.getDayOfWeek());
    }

    private List<AvailableSlotDTO> calculateSlotsForDay(Doctor doctor, LocalDate date) {
        List<Appointment> existingAppointments = appointmentRepository.findByDoctorIdAndAppointmentDate(doctor.getId(), date);
        List<LocalTime> bookedTimes = existingAppointments.stream()
                .map(Appointment::getStartTime)
                .collect(Collectors.toList());

        List<AvailableSlotDTO> slots = new ArrayList<>();
        LocalTime slotTime = doctor.getStartTime();
        int tokenCounter = 1;

        while (slotTime.isBefore(doctor.getEndTime())) {
            boolean isLunchTime = !slotTime.isBefore(doctor.getLunchStartTime())
                    && slotTime.isBefore(doctor.getLunchEndTime());

            boolean isBooked = bookedTimes.contains(slotTime);

            if (!isBooked && !isLunchTime) {
                // Pass the 'date' into the DTO here
                slots.add(new AvailableSlotDTO(date, slotTime, tokenCounter, true));
            }

            slotTime = slotTime.plusMinutes(doctor.getSlotDuration());
            tokenCounter++;
        }
        return slots;
    }
}