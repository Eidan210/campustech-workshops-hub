package com.campustech.hub.service;

import com.campustech.hub.dto.RatingRequest;
import com.campustech.hub.dto.RatingResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopRating;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRatingRepository;
import com.campustech.hub.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class WorkshopRatingService {

    private final WorkshopRatingRepository ratingRepository;
    private final WorkshopRepository workshopRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public WorkshopRatingService(WorkshopRatingRepository ratingRepository,
                                 WorkshopRepository workshopRepository,
                                 UserRepository userRepository,
                                 EnrollmentRepository enrollmentRepository) {
        this.ratingRepository = ratingRepository;
        this.workshopRepository = workshopRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public RatingResponse rate(Long workshopId, RatingRequest request, String email) {
        // 1. buscar el taller (si no existe → 404)
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found"));

        // 2. solo se califican talleres terminados (→ 409)
        if (workshop.getStatus() != WorkshopStatus.FINISHED) {
            throw new BusinessRuleException("Only finished workshops can be rated");
        }

        // 3. buscar al usuario que viene en el token
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 4. consulta derivada: ¿estuvo inscrito en ese taller? (→ 409)
        if (!enrollmentRepository.existsByUserIdAndWorkshopId(user.getId(), workshopId)) {
            throw new BusinessRuleException("You were not enrolled in this workshop");
        }

        // 5. crear, guardar y responder
        WorkshopRating rating = new WorkshopRating(request.score(), request.comment(), workshop, user);
        return toResponse(ratingRepository.save(rating));
    }

    private RatingResponse toResponse(WorkshopRating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getScore(),
                rating.getComment(),
                rating.getWorkshop().getId(),
                rating.getUser().getId()
        );
    }
}
