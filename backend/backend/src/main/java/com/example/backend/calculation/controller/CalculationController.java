package com.example.backend.calculation.controller;

import com.example.backend.auth.service.AuthenticatedUser;
import com.example.backend.calculation.dto.CalculationRequest;
import com.example.backend.calculation.dto.CalculationResult;
import com.example.backend.calculation.service.CalculationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/claims/{claimId}/calculation")
public class CalculationController {

    private final CalculationService calculationService;

    public CalculationController(CalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @PostMapping
    public CalculationResult calculate(@AuthenticationPrincipal AuthenticatedUser user,
                                       @PathVariable Long claimId,
                                       @RequestBody CalculationRequest request) {
        return calculationService.calculate(user, claimId, request);
    }
}