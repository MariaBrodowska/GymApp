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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GymControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private GymRepository gymRepository;
    @Autowired
    private MembershipPlanRepository planRepository;
    @Autowired
    private MemberRepository memberRepository;

    @BeforeEach
    void setUp() {
        memberRepository.deleteAll();
        planRepository.deleteAll();
        gymRepository.deleteAll();
    }

    @Test
    void shouldReturn201WhenCreatingValidGym() throws Exception {
        String json = """
                {
                    "name": "City Fit",
                    "address": "Street",
                    "phoneNumber": "123456789"
                }
                """;

        mockMvc.perform(post("/api/gyms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void shouldReturn409WhenGymNameExists() throws Exception {
        Gym existing = Gym.builder()
                .name("City Fit")
                .address("Street")
                .phoneNumber("123456789")
                .build();
        gymRepository.save(existing);

        String json = """
                {
                    "name": "City Fit",
                    "address": "Street",
                    "phoneNumber": "123456789"
                }
                """;

        mockMvc.perform(post("/api/gyms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn200AndListOfGyms() throws Exception {
        gymRepository.save(Gym.builder().name("Gym A").address("A1").phoneNumber("1").build());
        gymRepository.save(Gym.builder().name("Gym B").address("B2").phoneNumber("2").build());

        mockMvc.perform(get("/api/gyms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturn400WhenNameIsBlank() throws Exception {
        String json = """
                {
                    "name": "",
                    "address": "Street",
                    "phoneNumber": "123"
                }
                """;

        mockMvc.perform(post("/api/gyms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnRevenueReport() throws Exception {
        Gym gym = gymRepository.save(Gym.builder().name("Paco Gym").address("Street").phoneNumber("123456789").build());
        MembershipPlan plan = planRepository.save(MembershipPlan.builder().name("Pro")
                .type(PlanType.PREMIUM).monthlyPrice(new BigDecimal("100.00")).currency("PLN")
                .durationMonths(1).maxMembers(10).gym(gym).build());

        memberRepository.save(Member.builder().fullName("A").email("a@gmail.com").status(MemberStatus.ACTIVE).membershipPlan(plan).build());
        memberRepository.save(Member.builder().fullName("B").email("b@gmail.com").status(MemberStatus.ACTIVE).membershipPlan(plan).build());

        memberRepository.save(Member.builder().fullName("C").email("c@gmail.com").status(MemberStatus.CANCELLED).membershipPlan(plan).build());

        mockMvc.perform(get("/api/gyms/revenue-report"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gymName").value("Paco Gym"))
                .andExpect(jsonPath("$[0].currency").value("PLN"))
                .andExpect(jsonPath("$[0].totalMonthlyRevenue").value(200.00));
    }
}