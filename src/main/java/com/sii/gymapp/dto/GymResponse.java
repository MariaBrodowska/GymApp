package com.sii.gymapp.dto;

import com.sii.gymapp.model.Gym;

public record GymResponse(Long id, String name, String address, String phoneNumber) {
  public static GymResponse fromEntity(Gym gym) {
    return new GymResponse(gym.getId(), gym.getName(), gym.getAddress(), gym.getPhoneNumber());
  }
}