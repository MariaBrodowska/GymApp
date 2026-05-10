package com.sii.gymapp.controller;

import com.sii.gymapp.dto.MembershipPlanRequest;
import com.sii.gymapp.dto.MembershipPlanResponse;
import com.sii.gymapp.service.MembershipPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/gyms/{gymId}/membership-plans")
@RequiredArgsConstructor
public class MembershipPlanController {
  private final MembershipPlanService planService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MembershipPlanResponse createPlan(@PathVariable Long gymId, @Valid @RequestBody MembershipPlanRequest request) {
    try {
      return MembershipPlanResponse.fromEntity(planService.createPlan(gymId, request));
    } catch (IllegalArgumentException e) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
    } catch (IllegalStateException e) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
    }
  }

  @GetMapping
  public List<MembershipPlanResponse> getPlansForGym(@PathVariable Long gymId) {
    try {
        return planService.getPlansForGym(gymId).stream()
          .map(MembershipPlanResponse::fromEntity)
          .toList();
    } catch (IllegalArgumentException e) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
    }
  }
}