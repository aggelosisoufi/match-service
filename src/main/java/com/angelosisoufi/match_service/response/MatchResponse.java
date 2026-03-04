package com.angelosisoufi.match_service.response;

import com.angelosisoufi.match_service.entity.Sport;

import java.time.LocalDate;
import java.time.LocalTime;

public record MatchResponse(
        Long id,
        String description,
        LocalDate matchDate,
        LocalTime matchTime,
        String teamA,
        String teamB,
        Sport sport
) {}
