package com.sonnesen.proposals.infrastructure.proposal.model;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProposalRequest(
                @JsonProperty("customer_name") @NotBlank @Size(max = 255) String customerName,
                @JsonProperty("amount") @Min(0) BigDecimal amount,
                @JsonProperty("term_in_months") @Min(1) @Max(60) Integer termInMonths) {

}
