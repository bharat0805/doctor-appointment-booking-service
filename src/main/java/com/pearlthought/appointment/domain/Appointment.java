package com.pearlthought.appointment.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    @NotNull(message = "Doctor selection is mandatory")
    private Doctor doctor;

    @NotBlank(message = "Patient phone number is mandatory")
    private String patientPhoneNumber;

    private String patientName;

    private String reasonForVisit;

    @NotNull(message = "Appointment date is mandatory")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is mandatory")
    private LocalTime startTime;

    private Integer tokenNumber;

    // Optimistic Locking: Prevents two people from booking the same slot simultaneously
    @Version
    private Long version;
}
