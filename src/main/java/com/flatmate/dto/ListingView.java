package com.flatmate.dto;

import java.time.Instant;
import java.time.LocalDate;

public record ListingView(
        Long id, String title, String description, String homeType, String city, String area,
        int rent, int deposit, String furnishing, LocalDate availableFrom, String genderPref,
        Instant createdAt, boolean mine) {}