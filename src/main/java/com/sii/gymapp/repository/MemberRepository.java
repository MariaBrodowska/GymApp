package com.sii.gymapp.repository;

import com.sii.gymapp.dto.GymRevenueResponse;
import com.sii.gymapp.model.Member;
import com.sii.gymapp.model.MemberStatus;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    long countByMembershipPlanIdAndStatus(Long planId, MemberStatus status);

    boolean existsByEmail(String email);

    @Query("""
            SELECT new com.sii.gymapp.dto.GymRevenueResponse(g.name, p.currency, SUM(p.monthlyPrice))
            FROM Member m
            JOIN m.membershipPlan p
            JOIN p.gym g
            WHERE m.status = 'ACTIVE'
            GROUP BY g.name, p.currency
            """)
    List<GymRevenueResponse> calculateRevenueReport();
}