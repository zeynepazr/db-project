package com.buyticket.service;

import com.buyticket.dto.auth.AuthResponse;
import com.buyticket.dto.auth.LoginRequest;
import com.buyticket.dto.auth.RegisterRequest;
import com.buyticket.exception.BadRequestException;
import com.buyticket.exception.ResourceNotFoundException;
import com.buyticket.model.User;
import com.buyticket.model.UserRole;
import com.buyticket.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;

    public AuthService(UserRepository userRepository, PasswordService passwordService) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
    }

    public AuthResponse register(RegisterRequest request) {
        boolean exists = userRepository.findByEmailIgnoreCase(request.getEmail()).isPresent();
        if (exists) {
            throw new BadRequestException("This e-mail address is already registered.");
        }

        User user = new User(
                request.getName(),
                request.getSurname(),
                request.getEmail().toLowerCase(),
                request.getPhone(),
                request.getIdentityNumber(),
                passwordService.hash(request.getPassword()),
                1000,
                UserRole.CUSTOMER
        );
        return toResponse(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new BadRequestException("E-mail or password is incorrect."));

        if (!passwordService.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadRequestException("E-mail or password is incorrect.");
        }

        return toResponse(user);
    }

    public User requireUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getEmail(),
                user.getCredit()
        );
    }
}

