package com.campustech.hub.model;

import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.WorkshopFullException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkshopTest {

    // - creates a workshop with the given capacity, starting tomorrow
    private Workshop newWorkshop(int maxCapacity) {
        return new Workshop("Docker basics", "Intro to containers", "Ana", "DevOps",
                LocalDateTime.now().plusDays(1), maxCapacity);
    }

    // - checking values with assertEquals
    @Test
    void newWorkshop_startsScheduledWithAllSeatsAvailable() {
        // - Arrange + Act
        Workshop workshop = newWorkshop(10);

        // - Assert
        assertEquals(WorkshopStatus.SCHEDULED, workshop.getStatus());
        assertEquals(0, workshop.getOccupiedSeats());
        assertEquals(10, workshop.getAvailableSeats());
    }

    // - checking that an exception is thrown with assertThrows
    @Test
    void reserveSeat_throwsWhenWorkshopIsFull() {
        // Arrange
        Workshop workshop = newWorkshop(1);
        workshop.reserveSeat();

        // Act + Assert
        assertThrows(WorkshopFullException.class, workshop::reserveSeat);
    }

    // - reserveSeat increases occupiedSeats by 1
    @Test
    void reserveSeatIncreasingByOne(){
        Workshop workshop = newWorkshop(10);

        workshop.reserveSeat();
        assertEquals(1, workshop.getOccupiedSeats());
    }

    // - reserveSeat on a CANCELLED workshop throws BusinessRuleException
    @Test
    void reserveSeatOnCancelledWorkshop(){
        Workshop workshop = newWorkshop(10);
        workshop.changeStatus(WorkshopStatus.CANCELLED);

        assertThrows(BusinessRuleException.class, workshop::reserveSeat);
    }

    // - releaseSeat with no occupied seats throws BusinessRuleException
    @Test
    void releaseSeatWithNoOccupiedSeats(){
        Workshop workshop = newWorkshop(10);
        assertThrows(BusinessRuleException.class, workshop::releaseSeat);
    }

    // - changeStatus from SCHEDULED to FINISHED throws BusinessRuleException

    @Test
    void changeStatusFromScheduledToFinished(){
        Workshop workshop = newWorkshop(10);

        assertThrows(BusinessRuleException.class, () -> workshop.changeStatus(WorkshopStatus.FINISHED));
    }

    // - updateDetails with capacity below occupied seats throws BusinessRuleException
    @Test
    void updateDetailsWithCapacityBelowOccupiedSeats(){
        Workshop workshop = newWorkshop(10);
        workshop.reserveSeat();
        workshop.reserveSeat();

        assertThrows(BusinessRuleException.class, () -> workshop.updateDetails(
                "t",
                "d",
                "m",
                "c",
                LocalDateTime.now().plusDays(1),
                1
        ));
    }

}
