package com.example.backend.calculation.service;

import com.example.backend.auth.service.AuthenticatedUser;
import com.example.backend.calculation.dto.CalculationRequest;
import com.example.backend.calculation.dto.CalculationResult;
import com.example.backend.claim.service.ClaimService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
public class CalculationService {

    private final ClaimService claimService;
    private final PayableCalculator calculator = new PayableCalculator();

    public CalculationService(ClaimService claimService) {
        this.claimService = claimService;
    }

    public CalculationResult calculate(AuthenticatedUser user, Long claimId, CalculationRequest request) {
        claimService.get(user, claimId);
        try {
            return calculator.calculate(request.lines(), request.terms());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}