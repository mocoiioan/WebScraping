package com.autobrand.app.services;

import com.autobrand.app.dtos.LoginRequestDto;
import com.autobrand.app.dtos.LoginResponseDto;
import com.autobrand.app.entities.User;
import com.autobrand.app.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LoginResponseDto register(LoginRequestDto request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return new LoginResponseDto(false, "Username already exists", null, null);
        }

        User user = new User(request.getUsername(), request.getPassword());
        User savedUser = userRepository.save(user);

        return new LoginResponseDto(true, "Registration successful", savedUser.getId(), savedUser.getUsername());
    }

    public LoginResponseDto login(LoginRequestDto request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());

        if (userOpt.isEmpty()) {
            return new LoginResponseDto(false, "User not found", null, null);
        }

        User user = userOpt.get();

        if (request.getPassword().equals(user.getPassword())) {
            return new LoginResponseDto(true, "Login successful", user.getId(), user.getUsername());
        } else {
            return new LoginResponseDto(false, "Invalid password", null, null);
        }
    }
}