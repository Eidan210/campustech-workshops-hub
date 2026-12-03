package com.campustech.hub.service;

import com.campustech.hub.dto.WorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.repository.WorkshopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WorkshopService {
    private final WorkshopRepository workshopRepository;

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


}
