package com.campustech.hub.controller;

import com.campustech.hub.dto.ResourceRequest;
import com.campustech.hub.dto.ResourceResponse;
import com.campustech.hub.service.WorkshopResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Identifica la clase como un controlador REST.
@RestController

// EXAMEN: adaptar la ruta base según el enunciado.
@RequestMapping("/api/workshops/{workshopId}/resources")

// Genera el constructor para inyectar el servicio.
@RequiredArgsConstructor

// Agrupa los endpoints en Swagger.
@Tag(name = "Workshop Resources", description = "Gestión de materiales de apoyo")
public class WorkshopResourceController {

    // EXAMEN: inyectar el servicio correspondiente al módulo.
    private final WorkshopResourceService workshopResourceService;

    // Endpoint para agregar un nuevo recurso.
    @PostMapping

    // EXAMEN: cambiar el rol según los permisos solicitados.
    @PreAuthorize("hasRole('ADMIN')")

    @Operation(summary = "Agregar material de apoyo a un taller")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado"),
            @ApiResponse(responseCode = "409", description = "El taller está cancelado")
    })
    public ResponseEntity<ResourceResponse> addResource(
            @PathVariable Long workshopId,
            @Valid @RequestBody ResourceRequest request) {

        // Llama al servicio para ejecutar la lógica de negocio.
        ResourceResponse response =
                workshopResourceService.addResource(workshopId, request);

        // EXAMEN: adaptar el código HTTP al resultado solicitado.
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Endpoint para consultar los recursos de un taller.
    @GetMapping

    // Permite el acceso a ambos roles autenticados.
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")

    @Operation(summary = "Listar materiales de un taller")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recursos consultados correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public ResponseEntity<List<ResourceResponse>> getResourcesByWorkshop(
            @PathVariable Long workshopId) {

        // Consulta los recursos mediante el servicio.
        List<ResourceResponse> resources =
                workshopResourceService.getResourcesByWorkshop(workshopId);

        // Devuelve la lista de recursos con un código 200 OK.
        return ResponseEntity.ok(resources);
    }
}
