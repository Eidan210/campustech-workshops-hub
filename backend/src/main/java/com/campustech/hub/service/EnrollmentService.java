package com.campustech.hub.service;


import com.campustech.hub.dto.AttendanceRequest;
import com.campustech.hub.dto.AttendeeResponse;
import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.DuplicateEnrollmentException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.*;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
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

    @Transactional
    public EnrollmentResponse cancel(Long workshopId, String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with email "+email));
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(()-> new ResourceNotFoundException("Workshop not found with id "+workshopId));
        Enrollment enrollment = enrollmentRepository.findByUserIdAndWorkshopId(user.getId(),workshopId)
                .orElseThrow(()-> new ResourceNotFoundException("You are not enrolled in this workshop"));

        if(workshop.getStatus() != WorkshopStatus.SCHEDULED){
            throw new BusinessRuleException("You can only cancel before the workshop starts");
        }
        enrollment.cancel(LocalDateTime.now(clock));

        workshop.releaseSeat();

        return EnrollmentResponse.from(enrollment);
    }

    public List<EnrollmentResponse> myEnrollments(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with email "+email));

        List<Enrollment> myEnrollments = enrollmentRepository.findHistoryByUserId(user.getId());

        return myEnrollments.stream()
                .map(EnrollmentResponse::from)
                .toList();
    }

    public List<AttendeeResponse> attendees(Long workshopId){
        if (!workshopRepository.existsById(workshopId)){
            throw new ResourceNotFoundException("Workshop not found with Id "+workshopId);
        }

        List<Enrollment> attendees = enrollmentRepository.findAttendeesByWorkshopId(workshopId, EnrollmentStatus.ACTIVE);

        return attendees.stream()
                .map(AttendeeResponse::from)
                .toList();
    }

    @Transactional
    public EnrollmentResponse updateAttendance(Long id, Long workshop){
         attended =enrollmentRepository.findByUserIdAndWorkshopId(id, workshop)

    }
}
