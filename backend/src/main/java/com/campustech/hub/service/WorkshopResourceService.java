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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class WorkshopResourceService {
    private final WorkshopResourceRepository workshopResourceRepository;
    private final WorkshopRepository workshopRepository;

    public WorkshopResourceService(WorkshopResourceRepository workshopResourceRepository, WorkshopRepository workshopRepository) {
        this.workshopResourceRepository = workshopResourceRepository;
        this.workshopRepository = workshopRepository;
    }

    @Transactional
    public ResourceResponse addResource(Long workshopId, ResourceRequest request) {
        // buscar el taller (si no existe → 404)
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found"));

        // validar: no se agregan materiales a un taller cancelado (→ 409)
        if (workshop.getStatus() == WorkshopStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot add resources to a cancelled workshop");
        }

        // crear el material
        WorkshopResource resource = new WorkshopResource(request.title(), request.resourceUrl(), workshop);

        // guardar y responder
        return toResponse(workshopResourceRepository.save(resource));
    }

    public List<ResourceResponse> getResourcesByWorkshop(Long workshopId) {
        // verificar que el taller exista (→ 404)
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop not found");
        }

        // traer los materiales y convertirlos
        return workshopResourceRepository.findByWorkshopId(workshopId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ResourceResponse toResponse(WorkshopResource resource) {
        return new ResourceResponse(
                resource.getId(),
                resource.getTitle(),
                resource.getResourceUrl(),
                resource.getWorkshop().getId()
        );
    }




}