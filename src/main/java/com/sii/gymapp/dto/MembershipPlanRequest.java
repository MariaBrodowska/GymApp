package com.sii.gymapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record MembershipPlanRequest(
  @NotBlank String name,
  @NotNull @Positive BigDecimal price
) {}