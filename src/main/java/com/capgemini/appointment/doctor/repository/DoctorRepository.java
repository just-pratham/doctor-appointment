package com.capgemini.appointment.doctor.repository;

import java.util.List;
import java.util.UUID;

import com.capgemini.appointment.doctor.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    List<Doctor> findBySpecializationContainingIgnoreCase(String specialization);
}
