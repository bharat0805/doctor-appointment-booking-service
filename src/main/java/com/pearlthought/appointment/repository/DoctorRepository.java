package com.pearlthought.appointment.repository;

import com.pearlthought.appointment.domain.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {
}