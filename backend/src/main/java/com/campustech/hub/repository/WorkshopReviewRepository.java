package com.campustech.hub.repository;

import com.campustech.hub.model.WorkshopReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkshopReviewRepository extends JpaRepository<WorkshopReview, Long> {

    List<WorkshopReview> findByWorkshopId(Long workshopId);
}
