package com.angelosisoufi.match_service.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MatchOddsCreateRequest(
        @NotBlank(message = "Specifier is required")
        @Size(max = 10, message = "Specifier must not exceed 10 characters")
        String specifier,

        @NotNull(message = "Odd value is required")
        @DecimalMin(value = "0.01", message = "Odd must be at least 0.01")
        BigDecimal odd
) {}
