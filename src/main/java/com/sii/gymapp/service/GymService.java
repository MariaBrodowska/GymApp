package com.sii.gymapp.service;

import org.springframework.stereotype.Service;

import com.sii.gymapp.dto.GymRequest;
import com.sii.gymapp.dto.GymRevenueResponse;
import com.sii.gymapp.model.Gym;
import com.sii.gymapp.repository.GymRepository;
import com.sii.gymapp.repository.MemberRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GymService {
    private final GymRepository gymRepository;
    private final MemberRepository memberRepository;

    public Gym createGym(GymRequest request) {
        if (gymRepository.existsByName(request.name())) {
            throw new IllegalArgumentException("Gym with name '" + request.name() + "' already exists.");
        }

        Gym gym = Gym.builder()
                .name(request.name())
                .address(request.address())
                .phoneNumber(request.phoneNumber())
                .build();

        return gymRepository.save(gym);
    }

    public List<Gym> getAllGyms() {
        return gymRepository.findAll();
    }

    public List<GymRevenueResponse> getRevenueReport() {
        return memberRepository.calculateRevenueReport();
    }
}
