package com.campustech.hub.model;

import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.WorkshopFullException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;

@Entity
@Table(name = "workshops",
        indexes = @Index(name = "idx_workshop_status_starts_at",
                columnList = "status, starts_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class Workshop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private String mentor;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private LocalDateTime startsAt;

    @Column(nullable = false)
    private int maxCapacity;

    @Column(nullable = false)
    private int occupiedSeats;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkshopStatus status;

    @Version
    private Long version;

    public Workshop(String title, String description, String mentor, String category, LocalDateTime startsAt, int maxCapacity) {
        this.title = title;
        this.description = description;
        this.mentor = mentor;
        this.category = category;
        this.startsAt = startsAt;
        this.maxCapacity = maxCapacity;
        this.occupiedSeats = 0;
        this.status = WorkshopStatus.SCHEDULED;
    }

    public void reserveSeat(){
        if(!status.equals(WorkshopStatus.SCHEDULED)){
            throw new BusinessRuleException("Workshop is not open for enrollment");
        }
        if(getAvailableSeats() <= 0){
            throw new WorkshopFullException("There are no available seats for this workshop");
        }

        occupiedSeats += 1;
    }

    public void releaseSeat(){
        if(occupiedSeats <= 0){
            throw new BusinessRuleException("No occupied seats to release");
        }
        occupiedSeats -= 1;
    }

    public void changeStatus(WorkshopStatus newStatus){
        if(!status.canTransitionTo(newStatus)){
            throw new BusinessRuleException("Can't change the status from: "+ status+ " "+"to: "+newStatus);
        }
        this.status = newStatus;
    }

    public int getAvailableSeats(){
        return maxCapacity - occupiedSeats;
    }

    public boolean isOpenForEnrollment(){
        return status.equals(WorkshopStatus.SCHEDULED) && getAvailableSeats() > 0;
    }

    public void updateDetails(String title, String description, String mentor, String category, LocalDateTime startsAt, int maxCapacity) {
        if(status != WorkshopStatus.SCHEDULED){
            throw new BusinessRuleException("The status must be SCHEDULED to be updated");
        }
        if(maxCapacity < occupiedSeats){
            throw new BusinessRuleException("The capacity cannot be less than occupied seats");
        }
        this.title = title;
        this.description = description;
        this.mentor = mentor;
        this.category = category;
        this.startsAt = startsAt;
        this.maxCapacity = maxCapacity;
    }
}
