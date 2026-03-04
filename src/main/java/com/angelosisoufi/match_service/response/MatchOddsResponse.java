package com.angelosisoufi.match_service.response;

import java.math.BigDecimal;

public record MatchOddsResponse(
        Long id,
        String specifier,
        BigDecimal odd,
        Long matchId
) {}
