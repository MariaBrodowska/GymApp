package com.sii.gymapp.service;

import com.sii.gymapp.dto.MemberRequest;
import com.sii.gymapp.model.Member;
import com.sii.gymapp.model.MemberStatus;
import com.sii.gymapp.model.MembershipPlan;
import com.sii.gymapp.repository.MemberRepository;
import com.sii.gymapp.repository.MembershipPlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {
    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MembershipPlanRepository planRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    void shouldRegisterMemberWhenValid() {
        Long planId = 1L;
        MembershipPlan plan = MembershipPlan.builder().id(planId).maxMembers(10).build();
        MemberRequest request = new MemberRequest("Jan Kowalski", "jan@gmail.com");
        Member savedMember = Member.builder().id(1L).fullName("Jan Kowalski").email("jan@gmail.com").build();

        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));
        when(memberRepository.existsByEmail(request.email())).thenReturn(false);
        when(memberRepository.countByMembershipPlanIdAndStatus(planId, MemberStatus.ACTIVE)).thenReturn(5L);
        when(memberRepository.save(any(Member.class))).thenReturn(savedMember);

        Member result = memberService.registerMember(planId, request);

        assertNotNull(result);
        assertEquals("Jan Kowalski", result.getFullName());
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void shouldThrowExceptionWhenPlanNotFound() {
        Long planId = 99L;
        MemberRequest request = new MemberRequest("Jan Kowalski", "jan@gmail.com");

        when(planRepository.findById(planId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> memberService.registerMember(planId, request));
        verify(memberRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenEmailExists() {
        Long planId = 1L;
        MembershipPlan plan = MembershipPlan.builder().id(planId).maxMembers(10).build();
        MemberRequest request = new MemberRequest("Jan Kowalski", "jan@gmail.com");

        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));
        when(memberRepository.existsByEmail(request.email())).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> memberService.registerMember(planId, request));
        verify(memberRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenCapacityReached() {
        Long planId = 1L;
        MembershipPlan plan = MembershipPlan.builder().id(planId).maxMembers(10).build();
        MemberRequest request = new MemberRequest("Jan Kowalski", "jan@gmail.com");

        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));
        when(memberRepository.existsByEmail(request.email())).thenReturn(false);
        when(memberRepository.countByMembershipPlanIdAndStatus(planId, MemberStatus.ACTIVE)).thenReturn(10L);

        assertThrows(IllegalStateException.class, () -> memberService.registerMember(planId, request));
        verify(memberRepository, never()).save(any());
    }
}