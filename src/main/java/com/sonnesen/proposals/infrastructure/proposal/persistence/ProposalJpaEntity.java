package com.sonnesen.proposals.infrastructure.proposal.persistence;

import java.math.BigDecimal;
import java.time.Instant;

import com.sonnesen.proposals.domain.proposal.Proposal;
import com.sonnesen.proposals.domain.proposal.ProposalStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "proposals")
public class ProposalJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "customer_name", nullable = false, length = 255)
    private String customerName;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "term_in_months", nullable = false)
    private Integer termInMonths;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ProposalStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, updatable = true)
    private Instant updatedAt;

    public ProposalJpaEntity() {
    }

    public ProposalJpaEntity(Long proposalId, String customerName, BigDecimal amount2,
            Integer termInMonths, ProposalStatus status, Instant createdAt, Instant updatedAt) {
        this.id = proposalId;
        this.customerName = customerName;
        this.amount = amount2;
        this.termInMonths = termInMonths;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getTermInMonths() {
        return termInMonths;
    }

    public void setTermInMonths(Integer termInMonths) {
        this.termInMonths = termInMonths;
    }

    public ProposalStatus getStatus() {
        return status;
    }

    public void setStatus(ProposalStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Proposal toDomain() {
        return Proposal.with(getId(), getCustomerName(), getAmount(), getTermInMonths(),
                getStatus(), getCreatedAt(), getUpdatedAt());
    }

    public static ProposalJpaEntity from(Proposal proposal) {
        return new ProposalJpaEntity(proposal.getProposalId(), proposal.getCustomerName(),
                proposal.getAmount(), proposal.getTermInMonths(), proposal.getStatus(),
                proposal.getCreatedAt(), proposal.getUpdatedAt());
    }

}
