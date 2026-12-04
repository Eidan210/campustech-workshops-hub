package com.campustech.hub.model;

import java.util.Arrays;
import java.util.List;

public enum WorkshopStatus {
    SCHEDULED,
    IN_PROGRESS,
    FINISHED,
    CANCELLED;

    public boolean canTransitionTo(WorkshopStatus next){
        return switch(this){
            case SCHEDULED -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == FINISHED;
            case FINISHED, CANCELLED -> false;
        };
    }

    public List<WorkshopStatus> nextStates(){
        return Arrays.stream(values())
                .filter(this::canTransitionTo)
                .toList();
    }
}

