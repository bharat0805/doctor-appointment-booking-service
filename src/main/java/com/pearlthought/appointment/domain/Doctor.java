package com.pearlthought.appointment.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Doctor name is mandatory")
    private String name;

    private String specialization;

    @ElementCollection(targetClass = DayOfWeek.class)
    @CollectionTable(name = "doctor_available_days", joinColumns = @JoinColumn(name = "doctor_id"))
    @Enumerated(EnumType.STRING)
    @NotNull
    private Set<DayOfWeek> availableDays; // e.g., {MONDAY, TUESDAY, ...}

    @NotNull
    private LocalTime startTime; // e.g., 09:00

    @NotNull
    private LocalTime endTime; // e.g., 17:00

    @NotNull
    private Integer slotDuration; // 10, 15, or 30 (minutes)

    private Integer manualSlotLimit; // For Option 2 in your requirement

    @NotNull
    private LocalTime lunchStartTime; // e.g., 13:00

    @NotNull
    private LocalTime lunchEndTime;   // e.g., 14:00
}
