
package com.campustech.hub.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// Indica que esta clase representa una entidad de la base de datos.
@Entity

// EXAMEN: cambiar el nombre de la tabla si cambia la entidad.
@Table(name = "workshop_resources")

// Genera los métodos getter de todos los atributos.
@Getter

// Constructor vacío protegido requerido por JPA.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkshopResource {

    // ID generado automáticamente por la base de datos.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // EXAMEN: adaptar los atributos y sus restricciones
    // según los requerimientos del ejercicio.
    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 255)
    private String resourceUrl;

    // Muchos recursos pueden pertenecer a un mismo taller.
    // LAZY evita cargar el taller completo hasta que sea necesario.
    // EXAMEN: cambiar la entidad relacionada si el ejercicio lo pide.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    // Constructor utilizado para crear nuevos recursos.
    // El ID no se recibe porque se genera automáticamente.
    public WorkshopResource(String title, String resourceUrl,
                            Workshop workshop) {
        this.title = title;
        this.resourceUrl = resourceUrl;
        this.workshop = workshop;
    }
}
