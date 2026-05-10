package com.sii.gymapp.controller;

import com.sii.gymapp.model.Gym;
import com.sii.gymapp.model.MembershipPlan;
import com.sii.gymapp.repository.GymRepository;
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
class MembershipPlanControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GymRepository gymRepository;

    @Autowired
    private MembershipPlanRepository planRepository;

    private Gym testGym;

    @BeforeEach
    void setUp() {
        planRepository.deleteAll();
        gymRepository.deleteAll();

        testGym = gymRepository.save(Gym.builder()
                .name("City Fit")
                .address("Street")
                .phoneNumber("123456789")
                .build());
    }

    @Test
    void shouldReturn201WhenCreatingValidPlan() throws Exception {
        String json = """
                {
                    "name": "Karnet",
                    "price": 150.00
                }
                """;

        mockMvc.perform(post("/api/gyms/" + testGym.getId() + "/membership-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Karnet"))
                .andExpect(jsonPath("$.price").value(150.00));
    }

    @Test
    void shouldReturn409WhenPlanNameExistsInGym() throws Exception {
        planRepository.save(MembershipPlan.builder()
                .name("Karnet")
                .price(new BigDecimal("150.00"))
                .gym(testGym)
                .build());

        String json = """
                {
                    "name": "Karnet",
                    "price": 150.00
                }
                """;

        mockMvc.perform(post("/api/gyms/" + testGym.getId() + "/membership-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn400WhenPriceIsNegative() throws Exception {
        String json = """
                {
                    "name": "Karnet",
                    "price": -50.00
                }
                """;

        mockMvc.perform(post("/api/gyms/" + testGym.getId() + "/membership-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn200AndListOfPlans() throws Exception {
        planRepository.save(MembershipPlan.builder().name("Plan A").price(new BigDecimal("100")).gym(testGym).build());
        planRepository.save(MembershipPlan.builder().name("Plan B").price(new BigDecimal("200")).gym(testGym).build());

        mockMvc.perform(get("/api/gyms/" + testGym.getId() + "/membership-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}