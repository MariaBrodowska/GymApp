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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MemberControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private MembershipPlanRepository planRepository;

    @Autowired
    private GymRepository gymRepository;

    private MembershipPlan testPlan;

    @BeforeEach
    void setUp() {
        memberRepository.deleteAll();
        planRepository.deleteAll();
        gymRepository.deleteAll();

        Gym gym = gymRepository.save(Gym.builder()
                .name("Paco Gym")
                .address("Street")
                .phoneNumber("123456789")
                .build());

        testPlan = planRepository.save(MembershipPlan.builder()
                .name("Test Plan")
                .type(PlanType.BASIC)
                .monthlyPrice(new BigDecimal("100.00"))
                .currency("PLN")
                .durationMonths(1)
                .maxMembers(1)
                .gym(gym)
                .build());
    }

    @Test
    void shouldReturn201WhenRegisteringValidMember() throws Exception {
        String json = """
                {
                    "fullName": "Jan Kowalski",
                    "email": "jan@gmail.com"
                }
                """;

        mockMvc.perform(post("/api/membership-plans/" + testPlan.getId() + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.fullName").value("Jan Kowalski"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.startDate").exists());
    }

    @Test
    void shouldReturn409WhenEmailAlreadyExists() throws Exception {
        memberRepository.save(Member.builder()
                .fullName("Existing User")
                .email("jan@gmail.com")
                .status(MemberStatus.ACTIVE)
                .membershipPlan(testPlan)
                .build());

        String json = """
                {
                    "fullName": "New User",
                    "email": "jan@gmail.com"
                }
                """;

        mockMvc.perform(post("/api/membership-plans/" + testPlan.getId() + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn409WhenCapacityIsReached() throws Exception {
        memberRepository.save(Member.builder()
                .fullName("First User")
                .email("first@gmail.com")
                .status(MemberStatus.ACTIVE)
                .membershipPlan(testPlan)
                .build());

        String json = """
                {
                    "fullName": "Second User",
                    "email": "second@gmail.com"
                }
                """;

        mockMvc.perform(post("/api/membership-plans/" + testPlan.getId() + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn400WhenEmailIsInvalid() throws Exception {
        String json = """
                {
                    "fullName": "Jan Kowalski",
                    "email": "Not-email"
                }
                """;

        mockMvc.perform(post("/api/membership-plans/" + testPlan.getId() + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}