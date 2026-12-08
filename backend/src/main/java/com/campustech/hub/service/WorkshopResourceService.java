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
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkshopResourceService {

    // Dependencias inyectadas por constructor mediante Lombok.
    // EXAMEN: adaptar los repositorios a las entidades necesarias.
    private final WorkshopResourceRepository workshopResourceRepository;
    private final WorkshopRepository workshopRepository;

    // Agrega un nuevo recurso a un taller existente.
    @Transactional
    public ResourceResponse addResource(Long workshopId,
                                        ResourceRequest request) {

        // Busca el taller. Si no existe, devuelve un error 404.
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Taller no encontrado con id " + workshopId
                ));

        // EXAMEN: modificar esta condición según la regla
        // de negocio solicitada. BusinessRuleException genera un 409.
        if (workshop.getStatus() == WorkshopStatus.CANCELLED) {
            throw new BusinessRuleException(
                    "No se pueden agregar recursos a un taller cancelado"
            );
        }

        // Crea la entidad utilizando los datos del DTO.
        // EXAMEN: adaptar los parámetros al constructor de la entidad.
        WorkshopResource resource = new WorkshopResource(
                request.title(),
                request.resourceUrl(),
                workshop
        );

        // Guarda el recurso en la base de datos.
        WorkshopResource savedResource =
                workshopResourceRepository.save(resource);

        // Convierte la entidad guardada en el DTO de respuesta.
        return ResourceResponse.from(savedResource);
    }

    // Consulta todos los recursos asociados a un taller.
    public List<ResourceResponse> getResourcesByWorkshop(Long workshopId) {

        // Verifica que el taller exista antes de buscar sus recursos.
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException(
                    "Taller no encontrado con id " + workshopId
            );
        }

        // Consulta los recursos y convierte cada entidad en un DTO.
        // EXAMEN: adaptar la consulta y el DTO de respuesta.
        return workshopResourceRepository.findByWorkshopId(workshopId)
                .stream()
                .map(ResourceResponse::from)
                .toList();
    }
}
