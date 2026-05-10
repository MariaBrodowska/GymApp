package com.sii.gymapp.controller;

import com.sii.gymapp.model.Gym;
import com.sii.gymapp.repository.GymRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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

    @BeforeEach
    void setUp() {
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
}