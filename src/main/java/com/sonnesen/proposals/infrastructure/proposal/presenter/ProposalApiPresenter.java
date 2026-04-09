package com.sonnesen.proposals.infrastructure.proposal.presenter;

import java.math.BigDecimal;
import java.time.Instant;

import com.sonnesen.proposals.infrastructure.proposal.model.ProposalResponse;

public interface ProposalApiPresenter {

    static ProposalResponse present(Long proposalId, String customerName, Integer termInMonths,
            BigDecimal amount, String status, Instant createdAt, Instant updatedAt) {
        return new ProposalResponse(proposalId, customerName, amount, termInMonths, status,
                createdAt.toString(), updatedAt.toString());
    }
}
