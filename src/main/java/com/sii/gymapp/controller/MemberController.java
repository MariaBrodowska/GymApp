package com.sii.gymapp.controller;

import com.sii.gymapp.dto.MemberListResponse;
import com.sii.gymapp.dto.MemberRequest;
import com.sii.gymapp.dto.MemberResponse;
import com.sii.gymapp.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping("/membership-plans/{planId}/members")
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

    @GetMapping("/members")
    public List<MemberListResponse> getAllMembers() {
        return memberService.getAllMembers();
    }

    @PatchMapping("/members/{memberId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelMembership(@PathVariable Long memberId) {
        try {
            memberService.cancelMembership(memberId);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }
}