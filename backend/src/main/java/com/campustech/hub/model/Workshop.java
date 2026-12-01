package com.campustech.hub.model;

import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.WorkshopFullException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "workshops")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class Workshop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private String teacher;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private int availableSeats;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkshopStatus status;

    public Workshop(String title, String description, String teacher, String topic, LocalDateTime startDateTime, int capacity) {
        this.title = title;
        this.description = description;
        this.teacher = teacher;
        this.topic = topic;
        this.startDateTime = startDateTime;
        this.capacity = capacity;
        this.availableSeats = capacity;
        this.status = WorkshopStatus.OPEN;
    }

    public void reserveSeat(){
        if(availableSeats <= 0){
            throw new WorkshopFullException("There are no available seats on this Workshop "+ title + " " +id);
        }

        availableSeats -= 1;
    }

    public void releaseSeat(){
        if(availableSeats >= capacity){
            throw new BusinessRuleException("All seats are released");
        }
        availableSeats += 1;
    }
}
