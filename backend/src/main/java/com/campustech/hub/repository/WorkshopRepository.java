package com.campustech.hub.repository;

import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    List<Workshop> findByStatusOrderByStartsAtAsc(WorkshopStatus status);

    List<Workshop> findByCategoryIgnoreCaseOrderByStartsAtAsc(String category);

    List<Workshop> findByStatusAndCategoryIgnoreCaseOrderByStartsAtAsc(WorkshopStatus status, String category);

    List<Workshop> findAllByOrderByStartsAtAsc();
}
