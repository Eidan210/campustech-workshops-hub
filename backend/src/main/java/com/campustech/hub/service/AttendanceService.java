package com.campustech.hub.service;

import com.campustech.hub.dto.AttendanceResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import com.fasterxml.jackson.annotation.JacksonInject;

import java.util.Optional;

public class AttendanceService {

    private final WorkshopRepository workshopRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;


    public AttendanceService(WorkshopRepository workshopRepository, EnrollmentRepository enrollmentRepository, UserRepository userRepository) {
        this.workshopRepository = workshopRepository;
        this.enrollmentRepository = enrollmentRepository;

        this.userRepository = userRepository;
    }


public AttendanceResponse attendance(Long workshopId, User user){

//Buscar la inscripción del usuario en ese taller; si no existe, lanzar ResourceNotFoundException (404 Not Found).

    User user = userRepository.findByEmail(email)
            .orElseThrow(()-> new ResourceNotFoundException("User not found with email "+email));

    Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
            .orElseThrow(()-> new ResourceNotFoundException("Workshop not found with id "+workshopId));

    Enrollment enrollment = enrollmentRepository.findByUserIdAndWorkshopId(user.getId(),workshopId);

    if(workshop.getStatus() == WorkshopStatus.SCHEDULED && WorkshopStatus.CANCELLED){
        throw new BusinessRuleException("EL talle no puede estar cancelado ni programado");
    }


}
