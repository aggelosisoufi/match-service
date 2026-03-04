package com.angelosisoufi.match_service.projection;

import java.math.BigDecimal;

public interface MatchOddsView {
    Long getId();
    String getSpecifier();
    BigDecimal getOdd();
}
