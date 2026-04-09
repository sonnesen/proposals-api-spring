package com.sonnesen.proposals.infrastructure.proposal.model;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ProposalResponse(@JsonProperty("proposal_id") Long proposalId,
                @JsonProperty("customer_name") String customerName,
                @JsonProperty("amount") BigDecimal amount,
                @JsonProperty("term_in_months") Integer termInMonths,
                @JsonProperty("proposal_status") String proposalStatus,
                @JsonProperty("created_at") String createdAt,
                @JsonProperty("updated_at") String updatedAt) {

}
