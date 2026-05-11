package com.sii.gymapp.controller;

import com.sii.gymapp.dto.MemberListResponse;
import com.sii.gymapp.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberQueryController {
    private final MemberService memberService;

    @GetMapping
    public List<MemberListResponse> getAllMembers() {
        return memberService.getAllMembers();
    }
}