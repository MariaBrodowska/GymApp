package com.sii.gymapp.dto;

import com.sii.gymapp.model.Member;

import java.time.LocalDate;

public record MemberResponse(
        Long id,
        String fullName,
        String email,
        LocalDate startDate,
        String status,
        Long planId
) {
    public static MemberResponse fromEntity(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getFullName(),
                member.getEmail(),
                member.getStartDate(),
                member.getStatus().name(),
                member.getMembershipPlan().getId()
        );
    }
}