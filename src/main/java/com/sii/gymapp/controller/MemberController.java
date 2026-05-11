package com.sii.gymapp.controller;

import com.sii.gymapp.dto.MemberRequest;
import com.sii.gymapp.dto.MemberResponse;
import com.sii.gymapp.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/membership-plans/{planId}/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse registerMember(@PathVariable Long planId, @Valid @RequestBody MemberRequest request) {
        try {
            return MemberResponse.fromEntity(memberService.registerMember(planId, request));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }
}