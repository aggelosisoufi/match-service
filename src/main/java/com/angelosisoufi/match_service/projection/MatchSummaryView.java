package com.angelosisoufi.match_service.projection;

import com.angelosisoufi.match_service.entity.Sport;

import java.time.LocalDate;
import java.time.LocalTime;

public interface MatchSummaryView {
    Long getId();
    String getDescription();
    LocalDate getMatchDate();
    LocalTime getMatchTime();
    String getTeamA();
    String getTeamB();
    Sport getSport();
}
