package com.capgemini.appointment.appointment.service;

import java.util.List;
import java.util.UUID;

import com.capgemini.appointment.appointment.entity.Appointment;
import com.capgemini.appointment.appointment.enums.AppointmentStatus;
import com.capgemini.appointment.appointment.repository.AppointmentRepository;
import com.capgemini.appointment.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public Appointment createAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Appointment getAppointmentById(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }

    public Appointment cancelAppointment(UUID id) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return appointmentRepository.save(appointment);
    }
}
