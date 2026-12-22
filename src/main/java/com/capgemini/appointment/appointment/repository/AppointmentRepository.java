package com.capgemini.appointment.appointment.repository;

import java.util.List;
import java.util.UUID;

import com.capgemini.appointment.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatientEmail(String patientEmail);

    List<Appointment> findByDoctorId(UUID doctorId);
}
