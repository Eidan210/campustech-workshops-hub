package com.campustech.hub.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "workshop_reviews")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class WorkshopReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer rating;

    @Column(length = 300)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    public WorkshopReview(Integer rating, String comment, Workshop workshop) {
        this.rating = rating;
        this.comment = comment;
        this.workshop = workshop;
    }
}
