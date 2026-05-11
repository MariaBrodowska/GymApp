package com.sii.gymapp.controller;

import com.sii.gymapp.dto.GymRequest;
import com.sii.gymapp.dto.GymResponse;
import com.sii.gymapp.dto.GymRevenueResponse;
import com.sii.gymapp.service.GymService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/gyms")
@RequiredArgsConstructor
public class GymController {
    private final GymService gymService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GymResponse createGym(@Valid @RequestBody GymRequest request) {
        try {
            return GymResponse.fromEntity(gymService.createGym(request));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @GetMapping
    public List<GymResponse> getAllGyms() {
        return gymService.getAllGyms().stream()
                .map(GymResponse::fromEntity)
                .toList();
    }

    @GetMapping("/revenue-report")
    public List<GymRevenueResponse> getRevenueReport() {
        return gymService.getRevenueReport();
    }
}
