package com.campustech.hub.service;

import com.campustech.hub.dto.UserRequest;
import com.campustech.hub.dto.UserResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.model.Role;
import com.campustech.hub.model.User;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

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

    @Test
    void createSavesUserWithEncodedPasswordAndNormalizedEmail() {
        // Arrange (preparar)
        UserRequest request = new UserRequest("  Ana Pérez ", "  Ana@Gmail.COM ", "CampusTech2026", Role.USER);
        when(userRepository.existsByEmail("ana@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("CampusTech2026")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act (actuar)
        UserResponse response = userService.create(request);

        // Assert (verificar)
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertEquals("Ana Pérez", saved.getName());
        assertEquals("ana@gmail.com", saved.getEmail());
        assertEquals("hashed-password", saved.getPasswordHash());
        assertEquals(Role.USER, saved.getRole());

        assertEquals("ana@gmail.com", response.email());
        assertEquals("USER", response.role());
    }

    @Test
    void findAllReturnsUsersAsResponses() {
        // Arrange (preparar)
        User ana = new User("Ana Pérez", "ana@gmail.com", "hash-1", Role.USER);
        User luis = new User("Luis Gómez", "luis@gmail.com", "hash-2", Role.ADMIN);
        when(userRepository.findAll()).thenReturn(List.of(ana, luis));

        // Act (actuar)
        List<UserResponse> users = userService.findAll();

        // Assert (verificar)
        assertEquals(2, users.size());
        assertEquals("Ana Pérez", users.get(0).name());
        assertEquals("USER", users.get(0).role());
        assertEquals("Luis Gómez", users.get(1).name());
        assertEquals("ADMIN", users.get(1).role());
    }
}