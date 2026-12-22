package com.capgemini.appointment.config;

import java.util.List;

import com.capgemini.appointment.common.entity.User;
import com.capgemini.appointment.common.enums.Role;
import com.capgemini.appointment.common.repository.UserRepository;
import com.capgemini.appointment.doctor.entity.Doctor;
import com.capgemini.appointment.doctor.repository.DoctorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(
            DoctorRepository doctorRepository,
            UserRepository userRepository) {
        return args -> {
            if (doctorRepository.count() == 0) {
                doctorRepository.saveAll(List.of(
                        createDoctor("John Smith", "Cardiologist", 12),
                        createDoctor("Sarah Johnson", "Dermatologist", 8),
                        createDoctor("Michael Brown", "Dentist", 10)));
            }

            if (userRepository.count() == 0) {
                User patient = new User();
                patient.setName("Demo Patient");
                patient.setEmail("patient@test.com");
                patient.setRole(Role.PATIENT);
                userRepository.save(patient);
            }
        };
    }

    private Doctor createDoctor(String name, String specialization, int experience) {
        Doctor doctor = new Doctor();
        doctor.setName(name);
        doctor.setSpecialization(specialization);
        doctor.setExperience(experience);
        return doctor;
    }
}
