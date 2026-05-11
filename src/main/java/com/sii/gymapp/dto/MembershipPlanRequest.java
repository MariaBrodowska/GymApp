package com.sii.gymapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

import com.sii.gymapp.model.PlanType;

public record MembershipPlanRequest(
        @NotBlank String name,
        @NotNull PlanType type,
        @NotNull @Positive BigDecimal monthlyPrice,
        @NotBlank String currency,
        @NotNull @Positive Integer durationMonths,
        @NotNull @Positive Integer maxMembers
) {
}