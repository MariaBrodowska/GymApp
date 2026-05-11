package com.sii.gymapp.repository;

import com.sii.gymapp.model.Member;
import com.sii.gymapp.model.MemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    long countByMembershipPlanIdAndStatus(Long planId, MemberStatus status);

    boolean existsByEmail(String email);
}