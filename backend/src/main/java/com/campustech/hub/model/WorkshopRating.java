package com.campustech.hub.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "workshop_reviews")
@Getter
@NoArgsConstructor
public class WorkshopRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer rating;

    @Column(length = 200)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public WorkshopRating(Integer rating, String comment, Workshop workshop, User user) {
        this.rating = rating;
        this.comment = comment;
        this.workshop = workshop;
        this.user = user;
    }
}
