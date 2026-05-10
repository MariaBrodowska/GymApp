package com.sii.gymapp.dto;

import com.sii.gymapp.model.MembershipPlan;
import java.math.BigDecimal;

public record MembershipPlanResponse(Long id, String name, BigDecimal price, Long gymId) {
    public static MembershipPlanResponse fromEntity(MembershipPlan plan) {
      return new MembershipPlanResponse(plan.getId(), plan.getName(), plan.getPrice(), plan.getGym().getId());
    }
}