package com.sii.gymapp.service;

import com.sii.gymapp.dto.MembershipPlanRequest;
import com.sii.gymapp.model.Gym;
import com.sii.gymapp.model.MembershipPlan;
import com.sii.gymapp.repository.GymRepository;
import com.sii.gymapp.repository.MembershipPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MembershipPlanService {
    private final MembershipPlanRepository planRepository;
    private final GymRepository gymRepository;

    public MembershipPlan createPlan(Long gymId, MembershipPlanRequest request) {
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));

        if (planRepository.existsByNameAndGymId(request.name(), gymId)) {
            throw new IllegalStateException("Plan with this name already exists in this gym");
        }

        MembershipPlan plan = MembershipPlan.builder()
                .name(request.name())
                .type(request.type())
                .monthlyPrice(request.monthlyPrice())
                .currency(request.currency())
                .durationMonths(request.durationMonths())
                .maxMembers(request.maxMembers())
                .gym(gym)
                .build();

        return planRepository.save(plan);
    }

    public List<MembershipPlan> getPlansForGym(Long gymId) {
        if (!gymRepository.existsById(gymId)) {
            throw new IllegalArgumentException("Gym not found");
        }
        return planRepository.findAllByGymId(gymId);
    }
}