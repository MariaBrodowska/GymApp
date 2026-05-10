package com.sii.gymapp.repository;

import com.sii.gymapp.model.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {
    List<MembershipPlan> findAllByGymId(Long gymId);
    boolean existsByNameAndGymId(String name, Long gymId);
}