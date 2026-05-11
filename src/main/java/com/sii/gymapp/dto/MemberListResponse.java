package com.sii.gymapp.dto;

import com.sii.gymapp.model.Member;

public record MemberListResponse(
        Long id,
        String fullName,
        String email,
        String planName,
        String gymName,
        String status
) {
    public static MemberListResponse fromEntity(Member member) {
        return new MemberListResponse(
                member.getId(),
                member.getFullName(),
                member.getEmail(),
                member.getMembershipPlan().getName(),
                member.getMembershipPlan().getGym().getName(),
                member.getStatus().name()
        );
    }
}