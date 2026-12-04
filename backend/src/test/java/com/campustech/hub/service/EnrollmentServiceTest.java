package com.campustech.hub.service;

import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.exception.DuplicateEnrollmentException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.exception.WorkshopFullException;
import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.EnrollmentStatus;
import com.campustech.hub.model.Role;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    private static final Long WORKSHOP_ID = 1L;
    private static final String EMAIL = "ana@campus.com";

    // - fixed clock: every "now" in the service is 2026-12-01 at 10:00 in Bogota
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-01T15:00:00Z"), ZoneId.of("America/Bogota"));
    private static final LocalDateTime NOW = LocalDateTime.now(FIXED_CLOCK);

    // - fake repositories: Mockito answers only what we tell it to
    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WorkshopRepository workshopRepository;

    private EnrollmentService enrollmentService;

    private User user;

    // - runs before each test: builds the service by hand with the mocks and the fixed clock
    @BeforeEach
    void setUp() {
        enrollmentService = new EnrollmentService(enrollmentRepository, userRepository, FIXED_CLOCK, workshopRepository);
        user = new User("Ana", EMAIL, "hash", Role.USER);
    }

    // - creates a workshop with the given capacity, starting tomorrow
    private Workshop newWorkshop(int maxCapacity) {
        return new Workshop("Docker basics", "Intro to containers", "Ana", "DevOps",
                NOW.plusDays(1), maxCapacity);
    }

    // - first enrollment: saves a new ACTIVE enrollment and reserves a seat
    @Test
    void enroll_firstTime_savesNewEnrollmentAndReservesSeat() {
        // - Arrange
        Workshop workshop = newWorkshop(10);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(workshopRepository.findByIdForUpdate(WORKSHOP_ID)).thenReturn(Optional.of(workshop));
        when(enrollmentRepository.findByUserIdAndWorkshopId(any(), eq(WORKSHOP_ID))).thenReturn(Optional.empty());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // - Act
        EnrollmentResponse response = enrollmentService.enroll(WORKSHOP_ID, EMAIL);

        // - Assert
        assertEquals(EnrollmentStatus.ACTIVE, response.status());
        assertEquals(NOW, response.enrolledAt());
        assertEquals(1, workshop.getOccupiedSeats());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    // - already ACTIVE: throws DuplicateEnrollmentException and never saves nor takes a seat
    @Test
    void enroll_whenAlreadyActive_throwsDuplicate() {
        // - Arrange
        Workshop workshop = newWorkshop(10);
        Enrollment active = new Enrollment(user, workshop, NOW);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(workshopRepository.findByIdForUpdate(WORKSHOP_ID)).thenReturn(Optional.of(workshop));
        when(enrollmentRepository.findByUserIdAndWorkshopId(any(), eq(WORKSHOP_ID))).thenReturn(Optional.of(active));

        // - Act + Assert
        assertThrows(DuplicateEnrollmentException.class, () -> enrollmentService.enroll(WORKSHOP_ID, EMAIL));
        assertEquals(0, workshop.getOccupiedSeats());
        verify(enrollmentRepository, never()).save(any());
    }

    // - full workshop: throws WorkshopFullException and never saves
    @Test
    void enroll_whenWorkshopIsFull_throwsWorkshopFull() {
        // - Arrange
        Workshop workshop = newWorkshop(1);
        workshop.reserveSeat();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(workshopRepository.findByIdForUpdate(WORKSHOP_ID)).thenReturn(Optional.of(workshop));
        when(enrollmentRepository.findByUserIdAndWorkshopId(any(), eq(WORKSHOP_ID))).thenReturn(Optional.empty());

        // - Act + Assert
        assertThrows(WorkshopFullException.class, () -> enrollmentService.enroll(WORKSHOP_ID, EMAIL));
        verify(enrollmentRepository, never()).save(any());
    }

    // - previously CANCELLED: reactivates the same row instead of creating a new one
    @Test
    void enroll_whenPreviouslyCancelled_reactivatesSameEnrollment() {
        // - Arrange
        Workshop workshop = newWorkshop(10);
        Enrollment cancelled = new Enrollment(user, workshop, NOW.minusDays(3));
        cancelled.cancel(NOW.minusDays(2));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(workshopRepository.findByIdForUpdate(WORKSHOP_ID)).thenReturn(Optional.of(workshop));
        when(enrollmentRepository.findByUserIdAndWorkshopId(any(), eq(WORKSHOP_ID))).thenReturn(Optional.of(cancelled));

        // - Act
        enrollmentService.enroll(WORKSHOP_ID, EMAIL);

        // - Assert
        assertEquals(EnrollmentStatus.ACTIVE, cancelled.getStatus());
        assertEquals(NOW, cancelled.getEnrolledAt());
        assertEquals(null, cancelled.getCancelledAt());
        assertEquals(1, workshop.getOccupiedSeats());
        verify(enrollmentRepository, never()).save(any());
    }

    // - cancel: marks the enrollment as CANCELLED and releases the seat
    @Test
    void cancel_releasesSeatAndMarksEnrollmentCancelled() {
        // - Arrange
        Workshop workshop = newWorkshop(10);
        workshop.reserveSeat();
        Enrollment active = new Enrollment(user, workshop, NOW.minusDays(1));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(workshopRepository.findByIdForUpdate(WORKSHOP_ID)).thenReturn(Optional.of(workshop));
        when(enrollmentRepository.findByUserIdAndWorkshopId(any(), eq(WORKSHOP_ID))).thenReturn(Optional.of(active));

        // - Act
        EnrollmentResponse response = enrollmentService.cancel(WORKSHOP_ID, EMAIL);

        // - Assert
        assertSame(EnrollmentStatus.CANCELLED, response.status());
        assertEquals(NOW, active.getCancelledAt());
        assertEquals(0, workshop.getOccupiedSeats());
    }

    // - unknown user: throws ResourceNotFoundException (404) and never touches the workshop
    @Test
    void enroll_whenUserDoesNotExist_throwsNotFound() {
        // - Arrange
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        // - Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> enrollmentService.enroll(WORKSHOP_ID, EMAIL));
        verify(workshopRepository, never()).findByIdForUpdate(any());
    }

}
