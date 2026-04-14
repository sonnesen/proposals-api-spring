package com.sonnesen.proposals.infrastructure.configuration.usecases;

import java.util.Objects;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sonnesen.proposals.application.proposal.gateway.ProposalGateway;
import com.sonnesen.proposals.application.proposal.usecase.approve.ApproveProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.approve.DefaultApproveProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.cancel.CancelProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.cancel.DefaultCancelProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.create.CreateProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.create.DefaultCreateProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.get.DefaultGetProposalByIdUseCase;
import com.sonnesen.proposals.application.proposal.usecase.get.GetProposalByIdUseCase;
import com.sonnesen.proposals.application.proposal.usecase.list.DefaultListProposalsUseCase;
import com.sonnesen.proposals.application.proposal.usecase.list.ListProposalsUseCase;
import com.sonnesen.proposals.application.proposal.usecase.reject.DefaultRejectProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.reject.RejectProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.update.DefaultUpdateProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.update.UpdateProposalUseCase;

@Configuration
public class ProposalUseCaseConfig {

    private final ProposalGateway proposalGateway;

    public ProposalUseCaseConfig(final ProposalGateway proposalGateway) {
        this.proposalGateway = Objects.requireNonNull(proposalGateway, "proposalGateway must not be null");
    }

    @Bean
    ApproveProposalUseCase approveProposalUseCase() {
        return new DefaultApproveProposalUseCase(proposalGateway);
    }

    @Bean
    CancelProposalUseCase cancelProposalUseCase() {
        return new DefaultCancelProposalUseCase(proposalGateway);
    }

    @Bean
    CreateProposalUseCase createProposalUseCase() {
        return new DefaultCreateProposalUseCase(proposalGateway);
    }

    @Bean
    GetProposalByIdUseCase getProposalByIdUseCase() {
        return new DefaultGetProposalByIdUseCase(proposalGateway);
    }

    @Bean
    ListProposalsUseCase listProposalsUseCase() {
        return new DefaultListProposalsUseCase(proposalGateway);
    }

    @Bean
    RejectProposalUseCase rejectProposalUseCase() {
        return new DefaultRejectProposalUseCase(proposalGateway);
    }

    @Bean
    UpdateProposalUseCase updateProposalUseCase() {
        return new DefaultUpdateProposalUseCase(proposalGateway);
    }
}
