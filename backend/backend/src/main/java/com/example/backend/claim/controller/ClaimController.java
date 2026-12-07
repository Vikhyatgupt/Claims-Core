package com.example.backend.claim.controller;

import com.example.backend.auth.service.AuthenticatedUser;
import com.example.backend.claim.dto.ClaimListResponse;
import com.example.backend.claim.dto.ClaimSummary;
import com.example.backend.claim.service.ClaimService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping
    public ClaimListResponse list(@AuthenticationPrincipal AuthenticatedUser user,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        return claimService.list(user, page, size);
    }

    @GetMapping("/{id}")
    public ClaimSummary get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return claimService.get(user, id);
    }
}