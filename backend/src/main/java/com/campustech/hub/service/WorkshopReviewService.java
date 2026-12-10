package com.campustech.hub.service;

import com.campustech.hub.dto.ReviewRequest;
import com.campustech.hub.dto.ReviewResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopReview;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.WorkshopRepository;
import com.campustech.hub.repository.WorkshopReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class WorkshopReviewService {

    private final WorkshopReviewRepository reviewRepository;
    private final WorkshopRepository workshopRepository;

    public WorkshopReviewService(WorkshopReviewRepository reviewRepository,
                                 WorkshopRepository workshopRepository) {
        this.reviewRepository = reviewRepository;
        this.workshopRepository = workshopRepository;
    }

    @Transactional
    public ReviewResponse addReview(Long workshopId, ReviewRequest request) {
        // buscar el taller (si no existe → 404)
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found"));

        // validar: solo se pueden reseñar talleres terminados (→ 409)
        if (workshop.getStatus() != WorkshopStatus.FINISHED) {
            throw new BusinessRuleException("Only finished workshops can be reviewed");
        }

        // crear la reseña
        WorkshopReview review = new WorkshopReview(request.rating(), request.comment(), workshop);

        // guardar y responder
        return toResponse(reviewRepository.save(review));
    }

    public List<ReviewResponse> getReviewsByWorkshop(Long workshopId) {
        // verificar que el taller exista (→ 404)
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop not found");
        }

        // traer las reseñas y convertirlas
        return reviewRepository.findByWorkshopId(workshopId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReviewResponse toResponse(WorkshopReview review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getWorkshop().getId()
        );
    }
}
