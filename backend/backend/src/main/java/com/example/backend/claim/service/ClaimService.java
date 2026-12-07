package com.example.backend.claim.service;

import com.example.backend.auth.service.AuthenticatedUser;
import com.example.backend.claim.dto.ClaimListResponse;
import com.example.backend.claim.dto.ClaimSummary;
import com.example.backend.claim.entity.Claim;
import com.example.backend.claim.repository.ClaimRepository;
import com.example.backend.company.repository.CompanyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClaimService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ClaimRepository claims;
    private final CompanyRepository companies;

    public ClaimService(ClaimRepository claims, CompanyRepository companies) {
        this.claims = claims;
        this.companies = companies;
    }

    @Transactional(readOnly = true)
    public ClaimListResponse list(AuthenticatedUser user, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Page<Claim> result = claims.findByCompanyId(
                user.companyId(),
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt", "id")));

        String companyName = companies.findById(user.companyId())
                .map(c -> c.getName())
                .orElse("");

        return new ClaimListResponse(
                user.companyId(),
                companyName,
                result.getTotalElements(),
                safePage,
                safeSize,
                result.getContent().stream().map(ClaimService::toSummary).toList());
    }

    @Transactional(readOnly = true)
    public ClaimSummary get(AuthenticatedUser user, Long id) {
        return claims.findByIdAndCompanyId(id, user.companyId())
                .map(ClaimService::toSummary)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Claim not found"));
    }

    private static ClaimSummary toSummary(Claim c) {
        return new ClaimSummary(c.getId(), c.getClaimNumber(), c.getStage(), c.getCreatedAt());
    }
}