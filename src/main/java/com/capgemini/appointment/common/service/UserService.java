package com.capgemini.appointment.common.service;

import java.util.List;
import java.util.UUID;

import com.capgemini.appointment.common.entity.User;
import com.capgemini.appointment.common.repository.UserRepository;
import com.capgemini.appointment.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
