package com.flatmate.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ListingRequest(

        @NotBlank @Size(max = 80)
        String title,

        @NotBlank @Size(max = 1000)
        String description,

        @NotBlank @Pattern(regexp = "ROOM|ONE_RK|ONE_BHK|TWO_BHK|THREE_BHK_PLUS|PG")
        String homeType,

        @NotBlank @Size(max = 40)
        String city,

        @NotBlank @Size(max = 40)
        String area,

        @Min(500) @Max(500000)
        int rent,

        @Min(0) @Max(2000000)
        int deposit,

        @NotBlank @Pattern(regexp = "UNFURNISHED|SEMI|FURNISHED")
        String furnishing,

        @NotNull @FutureOrPresent
        LocalDate availableFrom,

        @NotBlank @Pattern(regexp = "ANY|MALE|FEMALE")
        String genderPref,

        @AssertTrue(message = "Owner hone ki ghoshna zaroori hai")
        boolean ownerDeclared
) {}