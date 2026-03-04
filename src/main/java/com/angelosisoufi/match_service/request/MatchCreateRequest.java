package com.angelosisoufi.match_service.request;

import com.angelosisoufi.match_service.entity.Sport;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record MatchCreateRequest(
        @NotBlank(message = "Description is required")
        @Size(max = 200, message = "Description must not exceed 200 characters")
        String description,

        @NotNull(message = "Match date is required")
        LocalDate matchDate,

        @NotNull(message = "Match time is required")
        LocalTime matchTime,

        @NotBlank(message = "Team A is required")
        @Size(max = 50, message = "Team A must not exceed 50 characters")
        String teamA,

        @NotBlank(message = "Team B is required")
        @Size(max = 50, message = "Team B must not exceed 50 characters")
        String teamB,

        @NotNull(message = "Sport is required")
        Sport sport
) {}
