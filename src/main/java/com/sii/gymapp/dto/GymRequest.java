package com.sii.gymapp.dto;

import jakarta.validation.constraints.NotBlank;

public record GymRequest(
  @NotBlank(message = "Gym name cannot be empty")
  String name,
  String address,
  String phoneNumber
){}
