package com.campustech.hub.repository;

import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByUserIdAndWorkshopIdAndStatus(Long userId, Long workshopId,EnrollmentStatus status);

    boolean existsByUserId(Long userId);

    boolean existsByUserIdAndWorkshopId(Long userId, Long workshopId);

    Optional<Enrollment> findByUserIdAndWorkshopId(Long userId, Long workshopId);

    @Query("Select e FROM Enrollment e JOIN FETCH e.workshop WHERE e.user.id = :userId ORDER BY e.enrolledAt DESC")
    List<Enrollment> findHistoryByUserId(@Param("userId")Long userId);

    @Query("Select e FROM Enrollment e JOIN FETCH e.user WHERE e.workshop.id = :workshopId AND e.status = :status ORDER BY e.enrolledAt ASC")
    List<Enrollment> findAttendeesByWorkshopId(@Param("workshopId")Long workshopId, @Param("status") EnrollmentStatus status);
}
