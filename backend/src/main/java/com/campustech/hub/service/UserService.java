package com.campustech.hub.service;


import com.campustech.hub.dto.UserRequest;
import com.campustech.hub.dto.UserResponse;
import com.campustech.hub.dto.UserUpdateRequest;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.User;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;


    public UserService(UserRepository userRepository, EnrollmentRepository enrollmentRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new BusinessRuleException("Email is already registered");
        }

        User user = new User(
                request.name().strip(),
                email,
                passwordEncoder.encode(request.password()),
                request.role()
        );

        User saved = userRepository.save(user);

        return toResponse(saved);

    }

    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));

        String email = normalizeEmail(request.email());

        // The email may stay the same, but it cannot belong to another user
        if (userRepository.findByEmail(email).filter(other -> !other.getId().equals(id)).isPresent()) {
            throw new BusinessRuleException("Email is already registered");
        }

        user.update(request.name().strip(), email, request.role());

        if (request.password() != null && !request.password().isBlank()) {
            user.changePasswordHash(passwordEncoder.encode(request.password()));
        }

        return toResponse(user);
    }

    @Transactional
    public void delete(Long id, String currentEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));

        if (user.getEmail().equals(currentEmail)) {
            throw new BusinessRuleException("You cannot delete your own account");
        }

        // Enrollments reference the user, so deleting would break them
        if (enrollmentRepository.existsByUserId(id)) {
            throw new BusinessRuleException("User has enrollments and cannot be deleted");
        }

        userRepository.delete(user);
    }

    private String normalizeEmail(String email) {

        return email.strip().toLowerCase(Locale.ROOT);

    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
