package com.sii.gymapp.service;

import com.sii.gymapp.dto.MemberRequest;
import com.sii.gymapp.model.Member;
import com.sii.gymapp.model.MemberStatus;
import com.sii.gymapp.model.MembershipPlan;
import com.sii.gymapp.repository.MemberRepository;
import com.sii.gymapp.repository.MembershipPlanRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

import com.sii.gymapp.dto.MemberListResponse;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;

    public Member registerMember(Long planId, MemberRequest request) {
        MembershipPlan plan = planRepository.findById(planId).orElseThrow(() -> new IllegalArgumentException("Membership plan not found"));

        if (memberRepository.existsByEmail(request.email())) {
            throw new IllegalStateException("Email is already registered");
        }

        long activeMembersCount = memberRepository.countByMembershipPlanIdAndStatus(planId, MemberStatus.ACTIVE);

        if (activeMembersCount >= plan.getMaxMembers()) {
            throw new IllegalStateException("Membership plan has reached maximum capacity");
        }

        Member member = Member.builder().fullName(request.fullName()).email(request.email()).membershipPlan(plan).build();

        return memberRepository.save(member);
    }

    public List<MemberListResponse> getAllMembers() {
        return memberRepository.findAll().stream()
                .map(MemberListResponse::fromEntity)
                .toList();
    }

    public void cancelMembership(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        if (member.getStatus() == MemberStatus.CANCELLED) {
            throw new IllegalStateException("Membership is already cancelled");
        }

        member.setStatus(MemberStatus.CANCELLED);
        memberRepository.save(member);
    }
}