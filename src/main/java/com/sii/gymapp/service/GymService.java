package com.sii.gymapp.service;

import org.springframework.stereotype.Service;
import com.sii.gymapp.model.Gym;
import com.sii.gymapp.repository.GymRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GymService {
    private final GymRepository gymRepository;

    public Gym createGym(Gym gym) {
      if (gymRepository.existsByName(gym.getName())) {
        throw new IllegalArgumentException("Gym with name '" + gym.getName() + "' already exists.");
      }
      return gymRepository.save(gym);
    }

    public List<Gym> getAllGyms() {
        return gymRepository.findAll();
    }
}
