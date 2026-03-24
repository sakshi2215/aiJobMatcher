package com.sakshi.aijobmatcher.service;

import com.sakshi.aijobmatcher.dto.CreateUserRequest;
import com.sakshi.aijobmatcher.dto.UserResponse;
import com.sakshi.aijobmatcher.entity.User;
import com.sakshi.aijobmatcher.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;


    public UserResponse createUser(CreateUserRequest dto) {

        userRepository.findByEmail(dto.getEmail())
                .ifPresent(u -> {
                    throw new RuntimeException("Email already exists");
                });

        User user = User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(dto.getPassword()) // later hash it
                .location(dto.getLocation())
                .experience(dto.getExperience())
                .build();

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }


    public UserResponse getUserById(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return mapToResponse(user);
    }


    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // -------------------------
    // MAPPER
    // -------------------------
    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .location(user.getLocation())
                .experience(user.getExperience())
                .build();
    }
}