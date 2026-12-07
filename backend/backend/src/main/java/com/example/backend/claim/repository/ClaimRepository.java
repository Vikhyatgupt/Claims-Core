package com.example.backend.claim.repository;

import com.example.backend.claim.entity.Claim;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Page<Claim> findByCompanyId(Long companyId, Pageable pageable);

    Optional<Claim> findByIdAndCompanyId(Long id, Long companyId);
}