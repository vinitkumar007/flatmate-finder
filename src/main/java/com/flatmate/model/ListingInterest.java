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

@Entity 
@Table(name = "listing_interests")
@Getter 
@Setter 
public class ListingInterest {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long listingId;
    private Long seekerId;
    private Long ownerId;

    @Column(nullable = false, length =20)
    private String status = "PENDING";

    private Instant createdAt = Instant.now();
    
}