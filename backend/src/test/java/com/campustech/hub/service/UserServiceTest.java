package com.campustech.hub.service;

import com.campustech.hub.dto.UserRequest;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.model.Role;
import com.campustech.hub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void createThrowsWhenEmailAlreadyExists() {
        // Arrange (preparar)
        UserRequest request = new UserRequest("Ana Pérez", "ana@gmail.com", "CampusTech2026", Role.USER);
        when(userRepository.existsByEmail("ana@gmail.com")).thenReturn(true);

        // Act + Assert (actuar y verificar)
        assertThrows(BusinessRuleException.class, () -> userService.create(request));

        verify(userRepository, never()).save(any());
    }

}