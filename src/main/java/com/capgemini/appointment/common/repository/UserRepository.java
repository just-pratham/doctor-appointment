package com.capgemini.appointment.common.repository;

import java.util.Optional;
import java.util.UUID;

import com.capgemini.appointment.common.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);
}
