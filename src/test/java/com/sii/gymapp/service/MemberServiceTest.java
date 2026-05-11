package com.sii.gymapp.service;

import com.sii.gymapp.dto.MemberRequest;
import com.sii.gymapp.model.Gym;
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

import java.util.List;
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

    @Test
    void shouldReturnAllMembers() {
        Gym gym = Gym.builder().name("Paco Gym").build();
        MembershipPlan plan = MembershipPlan.builder().name("Karnet").gym(gym).build();
        Member member = Member.builder().id(1L).fullName("Jan Kowalski").email("jan@gmail.com").status(MemberStatus.ACTIVE).membershipPlan(plan).build();

        when(memberRepository.findAll()).thenReturn(List.of(member));

        var result = memberService.getAllMembers();

        assertEquals(1, result.size());
        assertEquals("Jan Kowalski", result.get(0).fullName());
        assertEquals("Karnet", result.get(0).planName());
        assertEquals("Paco Gym", result.get(0).gymName());
    }

    @Test
    void shouldCancelMembershipWhenActive() {
        Member member = Member.builder().id(1L).status(MemberStatus.ACTIVE).build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        memberService.cancelMembership(1L);

        assertEquals(MemberStatus.CANCELLED, member.getStatus());
        verify(memberRepository).save(member);
    }

    @Test
    void shouldThrowExceptionWhenMemberNotFoundOnCancel() {
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> memberService.cancelMembership(99L));
        verify(memberRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenAlreadyCancelled() {
        Member member = Member.builder().id(1L).status(MemberStatus.CANCELLED).build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        assertThrows(IllegalStateException.class, () -> memberService.cancelMembership(1L));
        verify(memberRepository, never()).save(any());
    }
}