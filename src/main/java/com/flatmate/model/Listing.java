package com.flatmate.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "listings")
@Getter
@Setter
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long ownerId;

    @Column(nullable = false, length = 80)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 20)
    private String homeType;

    private String city;
    private String area;

    private int rent;
    private int deposit;

    @Column(nullable = false, length = 20)
    private String furnishing;

    private LocalDate availableFrom;

    @Column(nullable = false, length = 10)
    private String genderPref;

    private boolean ownerDeclared;

    @Column(nullable = false, length = 10)
    private String status = "ACTIVE";

    private Instant createdAt = Instant.now();
}