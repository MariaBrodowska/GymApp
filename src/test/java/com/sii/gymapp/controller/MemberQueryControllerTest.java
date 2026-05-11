package com.sii.gymapp.controller;

import com.sii.gymapp.model.*;
import com.sii.gymapp.repository.GymRepository;
import com.sii.gymapp.repository.MemberRepository;
import com.sii.gymapp.repository.MembershipPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MemberQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private MembershipPlanRepository planRepository;
    @Autowired
    private GymRepository gymRepository;

    @BeforeEach
    void setUp() {
        memberRepository.deleteAll();
        planRepository.deleteAll();
        gymRepository.deleteAll();
    }

    @Test
    void shouldReturnAllMembersWithDetails() throws Exception {
        Gym gym = gymRepository.save(Gym.builder()
                .name("Paco Gym").address("Street").phoneNumber("123456789").build());

        MembershipPlan plan = planRepository.save(MembershipPlan.builder()
                .name("Karnet").type(PlanType.BASIC).monthlyPrice(new BigDecimal("100"))
                .currency("PLN").durationMonths(1).maxMembers(10).gym(gym).build());

        memberRepository.save(Member.builder()
                .fullName("Jan").email("jan@gmail.com").membershipPlan(plan).build());
        memberRepository.save(Member.builder()
                .fullName("Katarzyna").email("katarzyna@gmail.com").membershipPlan(plan).build());

        mockMvc.perform(get("/api/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].gymName").value("Paco Gym"))
                .andExpect(jsonPath("$[0].planName").value("Karnet"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }
}