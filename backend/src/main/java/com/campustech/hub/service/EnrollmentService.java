package com.campustech.hub.service;


import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.exception.DuplicateEnrollmentException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.EnrollmentStatus;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final Clock clock;
    private final WorkshopRepository workshopRepository;

    @Transactional
    public EnrollmentResponse enroll(Long workshopId, String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with email "+email));
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(()-> new ResourceNotFoundException("Workshop not found with id "+workshopId));

        Optional<Enrollment> existing = enrollmentRepository.findByUserIdAndWorkshopId(user.getId(),workshopId);

        if (existing.isPresent() && existing.get().getStatus() == EnrollmentStatus.ACTIVE){
            throw new DuplicateEnrollmentException("You are already enrolled in this workshop");
        }

        workshop.reserveSeat();

        Enrollment enrollment;
        if (existing.isPresent()){
            enrollment = existing.get();
            enrollment.reactivate(LocalDateTime.now(clock));
        }else {
            enrollment = enrollmentRepository.save(new Enrollment(user,workshop,LocalDateTime.now(clock)));
        }

        return EnrollmentResponse.from(enrollment);
    }

}
