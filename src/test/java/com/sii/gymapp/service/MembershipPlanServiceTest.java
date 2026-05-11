package com.sii.gymapp.service;

import com.sii.gymapp.dto.MembershipPlanRequest;
import com.sii.gymapp.model.Gym;
import com.sii.gymapp.model.MembershipPlan;
import com.sii.gymapp.model.PlanType;
import com.sii.gymapp.repository.GymRepository;
import com.sii.gymapp.repository.MembershipPlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MembershipPlanServiceTest {

    @Mock
    private MembershipPlanRepository planRepository;

    @Mock
    private GymRepository gymRepository;

    @InjectMocks
    private MembershipPlanService planService;

    @Test
    void shouldCreatePlanWhenValid() {
        Long gymId = 1L;
        Gym gym = Gym.builder().id(gymId).name("Test Gym").build();
        MembershipPlanRequest request = new MembershipPlanRequest("Karnet", PlanType.BASIC, new BigDecimal("100.00"), "PLN", 1, 100);
        MembershipPlan savedPlan = MembershipPlan.builder()
                .id(1L)
                .name("Karnet")
                .type(PlanType.BASIC)
                .monthlyPrice(new BigDecimal("100.00"))
                .currency("PLN")
                .durationMonths(1)
                .maxMembers(100)
                .gym(gym)
                .build();

        when(gymRepository.findById(gymId)).thenReturn(Optional.of(gym));
        when(planRepository.existsByNameAndGymId("Karnet", gymId)).thenReturn(false);
        when(planRepository.save(any(MembershipPlan.class))).thenReturn(savedPlan);

        MembershipPlan result = planService.createPlan(gymId, request);

        assertNotNull(result);
        assertEquals("Karnet", result.getName());
        verify(planRepository).save(any(MembershipPlan.class));
    }

    @Test
    void shouldThrowExceptionWhenGymNotFoundOnCreate() {
        Long gymId = 99L;
        MembershipPlanRequest request = new MembershipPlanRequest("Karnet", PlanType.BASIC, new BigDecimal("100.00"), "PLN", 1, 100);

        when(gymRepository.findById(gymId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> planService.createPlan(gymId, request));
        verify(planRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPlanExistsInGym() {
        Long gymId = 1L;
        Gym gym = Gym.builder().id(gymId).name("Test Gym").build();
        MembershipPlanRequest request = new MembershipPlanRequest("Karnet", PlanType.BASIC, new BigDecimal("100.00"), "PLN", 1, 100);

        when(gymRepository.findById(gymId)).thenReturn(Optional.of(gym));
        when(planRepository.existsByNameAndGymId("Karnet", gymId)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> planService.createPlan(gymId, request));
        verify(planRepository, never()).save(any());
    }
}