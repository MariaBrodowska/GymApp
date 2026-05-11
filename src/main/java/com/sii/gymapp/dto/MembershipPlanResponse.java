package com.sii.gymapp.dto;

import com.sii.gymapp.model.MembershipPlan;
import com.sii.gymapp.model.PlanType;

import java.math.BigDecimal;

public record MembershipPlanResponse(
        Long id, String name, PlanType type, BigDecimal monthlyPrice,
        String currency, Integer durationMonths, Integer maxMembers, Long gymId
) {
    public static MembershipPlanResponse fromEntity(MembershipPlan p) {
        return new MembershipPlanResponse(p.getId(), p.getName(), p.getType(),
                p.getMonthlyPrice(), p.getCurrency(), p.getDurationMonths(),
                p.getMaxMembers(), p.getGym().getId());
    }
}