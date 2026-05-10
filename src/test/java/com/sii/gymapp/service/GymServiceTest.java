package com.sii.gymapp.service;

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
        Gym gym = Gym.builder()
          .name("Paco Gym")
          .address("Street")
          .phoneNumber("123456789")
          .build();
        when(gymRepository.existsByName("Paco Gym")).thenReturn(false);
        when(gymRepository.save(gym)).thenReturn(gym);

        Gym savedGym = gymService.createGym(gym);

        assertNotNull(savedGym);
        verify(gymRepository).save(gym);
    }

    @Test
    void shouldThrowExceptionWhenNameExists() {
        Gym gym = Gym.builder()
          .name("Paco Gym")
          .address("Street")
          .phoneNumber("123456789")
          .build();
        when(gymRepository.existsByName("Paco Gym")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> gymService.createGym(gym));
        verify(gymRepository, never()).save(any());
    }
}
