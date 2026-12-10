package com.campustech.hub.service;

import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.dto.WorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.EnrollmentStatus;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.WorkshopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WorkshopService {
    private final WorkshopRepository workshopRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public WorkshopResponse create(WorkshopRequest request){
        Workshop workshop = new Workshop(request.title(),request.description(), request.mentor(),request.category(),request.startsAt(),request.maxCapacity());
        Workshop save = workshopRepository.save(workshop);
        return WorkshopResponse.from(save);
    }

    public WorkshopResponse findById(Long id){
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Workshop not found with id "+id));
        return WorkshopResponse.from(workshop);
    }

    public List<WorkshopResponse> findAll(WorkshopStatus status, String category){
        List<Workshop> workshops;
        boolean hasCategory = category != null && !category.isBlank();

        if (status != null && hasCategory){
            workshops = workshopRepository.findByStatusAndCategoryIgnoreCaseOrderByStartsAtAsc(status,category);
        } else if (status != null) {
            workshops = workshopRepository.findByStatusOrderByStartsAtAsc(status);
        } else if (hasCategory) {
            workshops = workshopRepository.findByCategoryIgnoreCaseOrderByStartsAtAsc(category);
        }else {
            workshops = workshopRepository.findAllByOrderByStartsAtAsc();
        }

        return workshops.stream()
                .map(WorkshopResponse::from)
                .toList();
    }

    private Workshop findForUpdateOrThrow(Long id) {
        return workshopRepository.findByIdForUpdate(id)
                .orElseThrow(()->new ResourceNotFoundException("Workshop not found with id "+id));
    }

    @Transactional
    public WorkshopResponse update(Long id, WorkshopRequest request){
        Workshop workshop = findForUpdateOrThrow(id);
        workshop.updateDetails(
                request.title(),
                request.description(),
                request.mentor(),
                request.category(),
                request.startsAt(),
                request.maxCapacity()
        );
        return WorkshopResponse.from(workshop);
    }

    @Transactional
    public WorkshopResponse changeStatus(Long id, WorkshopStatus status){
        Workshop workshop = findForUpdateOrThrow(id);
        workshop.changeStatus(status);
        return WorkshopResponse.from(workshop);
    }

    //EXAMEN

    @Transactional
    public EnrollmentResponse updateAttendance(Long id, Long workshopId){
        Workshop workshop = enrollmentRepository.findByUserIdAndWorkshopId(id, workshopId).orElseThrow(()-> new ResourceNotFoundException("User not found"));

        if (workshop.getStatus() == WorkshopStatus.SCHEDULED) {
            throw new BusinessRuleException(
                    "No se pueden agregar recursos a un taller programado"
            );
        }
        if (workshop.getStatus()  == WorkshopStatus.CANCELLED) {
            throw new BusinessRuleException(
                    "No se pueden agregar recursos a un taller cancelado"
            );
        }

    }
}
