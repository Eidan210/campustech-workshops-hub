package com.campustech.hub.service;

import com.campustech.hub.dto.ReviewRequest;
import com.campustech.hub.dto.ReviewResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.*;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import com.campustech.hub.repository.WorkshopReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WorkshopReviewService {

    private final WorkshopReviewRepository workshopReviewRepository;
    private final WorkshopRepository workshopRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public ReviewResponse addReview(Long workshopId, String email, ReviewRequest request){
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

        if(workshopReviewRepository.existsByWorkshopIdAndUserId(workshopId, user.getId())){
            throw new BusinessRuleException("El usuario ya hizo una reseña");
        }

        WorkshopReview review = new WorkshopReview(request.rating(),request.comment(),workshop,user);
        WorkshopReview saved = workshopReviewRepository.save(review);

        return toResponse(saved);
    }

    public List<ReviewResponse> getReviewsByWorkshop(Long workshopId){
        workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("El taller con este id " + workshopId + " " + "No fue encontrado"));

        List<WorkshopReview> reviews = workshopReviewRepository.findByWorkshopId(workshopId);

        return reviews.stream()
                .map(this::toResponse)
                .toList();
    }

    private ReviewResponse toResponse(WorkshopReview review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getWorkshop().getId(),
                review.getUser().getId()
        );
    }
}