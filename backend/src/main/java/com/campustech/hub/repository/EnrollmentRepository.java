package com.campustech.hub.repository;

import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByUserIdAndWorkshopIdAndStatus(Long userId, Long workshopId,EnrollmentStatus status);

    Optional<Enrollment> findByUserIdAndWorkshopId(Long userId, Long workshopId);
}
