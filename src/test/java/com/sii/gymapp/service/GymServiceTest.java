package com.sii.gymapp.service;

import com.sii.gymapp.dto.GymRequest;
import com.sii.gymapp.model.Gym;
import com.sii.gymapp.repository.GymRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GymServiceTest {
    @Mock
    private GymRepository gymRepository;
    @InjectMocks
    private GymService gymService;

    @Test
    void shouldCreateGymWhenNameIsUnique() {
        GymRequest request = new GymRequest("Paco Gym", "Street", "123456789");
        Gym gym = Gym.builder()
                .name("Paco Gym")
                .address("Street")
                .phoneNumber("123456789")
                .build();

        when(gymRepository.existsByName("Paco Gym")).thenReturn(false);
        when(gymRepository.save(any(Gym.class))).thenReturn(gym);

        Gym savedGym = gymService.createGym(request);

        assertNotNull(savedGym);
        verify(gymRepository).save(any(Gym.class));
    }

    @Test
    void shouldThrowExceptionWhenNameExists() {
        GymRequest request = new GymRequest("Paco Gym", "Street", "123456789");
        when(gymRepository.existsByName("Paco Gym")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> gymService.createGym(request));
        verify(gymRepository, never()).save(any());
    }
}
