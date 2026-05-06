package com.pearlthought.appointment.web;

import com.pearlthought.appointment.dto.AvailableSlotDTO;
import com.pearlthought.appointment.service.AvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import com.pearlthought.appointment.service.AppointmentService;
import com.pearlthought.appointment.dto.AppointmentRequestDTO;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AvailabilityService availabilityService;
    private final AppointmentService appointmentService;

    @GetMapping("/availability/{doctorId}")
    public ResponseEntity<List<AvailableSlotDTO>> getAvailability(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {

        List<AvailableSlotDTO> availability = availabilityService.getNextAvailableSlots(doctorId, startDate);
        return ResponseEntity.ok(availability);
    }
    @PostMapping("/book")
    public ResponseEntity<String> bookAppointment(@Valid @RequestBody AppointmentRequestDTO request) {
        appointmentService.bookAppointment(request);
        return ResponseEntity.ok("Appointment successfully booked for " + request.getStartTime());
    }
}


