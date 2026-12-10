package com.campustech.hub.repository;

import com.campustech.hub.model.WorkshopRating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkshopRatingRepository extends JpaRepository<WorkshopRating, Long> {

    List<WorkshopRating> findByWorkshopId(Long workshopId);

    boolean existsByWorkshopIdAndUserId(Long workkshopId, Long userid);
}
