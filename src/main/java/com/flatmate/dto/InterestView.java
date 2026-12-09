package com.flatmate.dto;

public record InterestView(Long id, Long listingId, String listingTitle,
    Long seekerId, String seekerName, int seekerAge, String seekerOccupation) {}
