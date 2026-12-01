package com.campustech.hub.repository;

import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    List<Workshop> findByStatusOrderByStartsAtAsc(WorkshopStatus status);

    List<Workshop> findByCategoryIgnoreCaseOrderByStartsAtAsc(String category);

    List<Workshop> findByStatusAndCategoryIgnoreCaseOrderByStartsAtAsc(WorkshopStatus status, String category);

    List<Workshop> findAllByOrderByStartsAtAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Workshop w where w.id = :workshopId")
    Optional<Workshop> findByIdForUpdate(@Param("workshopId") Long workshopId);
}
