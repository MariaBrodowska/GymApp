package com.sii.gymapp.controller;

import com.sii.gymapp.model.Gym;
import com.sii.gymapp.service.GymService;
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
    public Gym createGym(@RequestBody Gym gym) {
        try {
            return gymService.createGym(gym);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @GetMapping
    public List<Gym> getAllGyms() {
        return gymService.getAllGyms();
    }
}
