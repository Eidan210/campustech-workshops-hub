package com.campustech.hub.service;

import com.campustech.hub.dto.RatingRequest;
import com.campustech.hub.dto.RatingResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.*;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import com.campustech.hub.repository.WorkshopRatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WorkshopRatingService {

    private final WorkshopRatingRepository workshopRatingRepository;
    private final WorkshopRepository workshopRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public RatingResponse addReview(Long workshopId, String email, RatingRequest request){
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(()-> new ResourceNotFoundException("El taller con este id "+workshopId+ " "+ "no fue encontrado"));

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("No se encontro usuario con este email: "+email));

        if (workshop.getStatus() != WorkshopStatus.FINISHED){
            throw new BusinessRuleException("Solo se pueden reseñar talleres finalizados");
        }

        boolean enrolled = enrollmentRepository.existsByUserIdAndWorkshopIdAndStatus(user.getId(),workshop.getId(),EnrollmentStatus.ACTIVE);

        if(!enrolled){
            throw new BusinessRuleException("No esta inscrito");
        }

        if(workshopRatingRepository.existsByWorkshopIdAndUserId(workshopId, user.getId())){
            throw new BusinessRuleException("El usuario ya hizo una reseña");
        }

        WorkshopRating review = new WorkshopRating(request.rating(),request.comment(),workshop,user);
        WorkshopRating saved = workshopRatingRepository.save(review);

        return toResponse(saved);
    }

    public List<RatingResponse> getReviewsByWorkshop(Long workshopId){
        workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("El taller con este id " + workshopId + " " + "No fue encontrado"));

        List<WorkshopRating> reviews = workshopRatingRepository.findByWorkshopId(workshopId);

        return reviews.stream()
                .map(this::toResponse)
                .toList();
    }

    private RatingResponse toResponse(WorkshopRating review) {
        return new RatingResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getWorkshop().getId(),
                review.getUser().getId()
        );
    }
}