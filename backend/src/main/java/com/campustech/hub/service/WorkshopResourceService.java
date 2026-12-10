package com.campustech.hub.service;

import com.campustech.hub.dto.ResourceRequest;
import com.campustech.hub.dto.ResourceResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopResource;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.WorkshopRepository;
import com.campustech.hub.repository.WorkshopResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WorkshopResourceService {
    private final WorkshopResourceRepository workshopResourceRepository;
    private final WorkshopRepository workshopRepository;


    @Transactional
    public ResourceResponse addResource(Long workshopId, ResourceRequest request) {
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found with id "+workshopId));
        if(workshop.getStatus() == WorkshopStatus.CANCELLED){
            throw new BusinessRuleException("Cannot add resources to a cancelled workshop");
        }

        WorkshopResource resource = new WorkshopResource(
                request.title(),
                request.resourceUrl(),
                workshop
        );

        WorkshopResource saved = workshopResourceRepository.save(resource);

        return new ResourceResponse(
                saved.getId(),
                saved.getTitle(),
                saved.getResourceUrl(),
                workshopId
        );
    }

    public List<ResourceResponse> getResourcesByWorkshop(Long workshopId){
        if (!workshopRepository.existsById(workshopId)){
            throw new ResourceNotFoundException("Workshop not found with id "+workshopId);
        }

        return workshopResourceRepository.findByWorkshopId(workshopId)
                .stream()
                .map(workshopResource -> new ResourceResponse(
                        workshopResource.getId(),
                        workshopResource.getTitle(),
                        workshopResource.getResourceUrl(),
                        workshopId
                )).toList();
    }
}