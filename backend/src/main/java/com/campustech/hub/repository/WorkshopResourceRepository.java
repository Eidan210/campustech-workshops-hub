package com.campustech.hub.repository;

import com.campustech.hub.model.WorkshopResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// JpaRepository recibe la entidad y el tipo de su ID.
// EXAMEN: cambiar estos tipos según la entidad solicitada.
public interface WorkshopResourceRepository
        extends JpaRepository<WorkshopResource, Long> {

    // Consulta derivada que busca todos los recursos de un taller.
    // Spring Data JPA genera la consulta automáticamente.
    // EXAMEN: adaptar el nombre del método según el atributo
    // por el cual se necesite realizar la búsqueda.
    List<WorkshopResource> findByWorkshopId(Long workshopId);

    //1. Consultar todos los recursos por el título.
    List<WorkshopResource> findByTitle(String title);

    // Comprobar si un taller ya tiene un recurso con determinado título.
    boolean existsByWorkshopIdAndTitle(Long workshopId, String title);

    // Contar cuántos recursos tiene un taller.
    long countByWorkshopId(Long workshopId);
}
