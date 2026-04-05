package com.finence.service;

import com.finence.dto.UpdateUserRequest;
import com.finence.dto.UserResponse;
import com.finence.exception.BadRequestException;
import com.finence.exception.ResourceNotFoundException;
import com.finence.model.User;
import com.finence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Get all users (Admin only)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
    }

    // Get user by ID (Admin only)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + id
                ));
        return UserResponse.from(user);
    }

    // Update user role and/or status (Admin only)
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + id
                ));

        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }

        userRepository.save(user);
        return UserResponse.from(user);
    }

    // Deactivate a user (Admin only)
    public UserResponse deactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + id
                ));

        if (!user.isActive()) {
            throw new BadRequestException("User is already inactive");
        }

        user.setActive(false);
        userRepository.save(user);
        return UserResponse.from(user);
    }

    // Activate a user (Admin only)
    public UserResponse activateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + id
                ));

        if (user.isActive()) {
            throw new BadRequestException("User is already active");
        }

        user.setActive(true);
        userRepository.save(user);
        return UserResponse.from(user);
    }

    // Helper: get current logged-in user entity
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with username: " + username
                ));
    }
}