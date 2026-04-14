package com.sonnesen.proposals.infrastructure.proposal.presenter;

import java.math.BigDecimal;
import java.time.Instant;

import com.sonnesen.proposals.infrastructure.proposal.model.ProposalResponse;

public interface ProposalApiPresenter {

    static ProposalResponse present(final Long proposalId, final String customerName, final Integer termInMonths,
            final BigDecimal amount, final String status, final Instant createdAt, final Instant updatedAt) {
        return new ProposalResponse(proposalId, customerName, amount, termInMonths, status,
                createdAt.toString(), updatedAt.toString());
    }
}
