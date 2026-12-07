package com.example.backend.claim.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false, updatable = false)
    private Long companyId;

    @Column(name = "branch_id", nullable = false, updatable = false)
    private Long branchId;

    @Column(name = "claim_number", nullable = false, updatable = false)
    private String claimNumber;

    @Column(nullable = false)
    private String stage;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected Claim() {
    }

    public Long getId() { 
    	return id;
    	}
    
    public Long getCompanyId() {
    	return companyId; 
    	}
    
    public Long getBranchId() { 
    	return branchId; 
    	}
    
    public String getClaimNumber() { 
    	return claimNumber; 
    	}
    
    public String getStage() {
    	return stage;
    	}
    
    public Instant getCreatedAt() { 
    	return createdAt; 
    	}
}