package com.sonnesen.proposals.infrastructure.api.controller;

import java.net.URI;
import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.sonnesen.proposals.application.proposal.usecase.approve.ApproveProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.cancel.CancelProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.create.CreateProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.create.CreateProposalUseCaseInput;
import com.sonnesen.proposals.application.proposal.usecase.get.GetProposalByIdUseCase;
import com.sonnesen.proposals.application.proposal.usecase.get.GetProposalByIdUseCaseOutput;
import com.sonnesen.proposals.application.proposal.usecase.list.ListProposalsUseCase;
import com.sonnesen.proposals.application.proposal.usecase.reject.RejectProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.update.UpdateProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.update.UpdateProposalUseCaseInput;
import com.sonnesen.proposals.domain.pagination.Page;
import com.sonnesen.proposals.domain.pagination.Pagination;
import com.sonnesen.proposals.infrastructure.api.ProposalApi;
import com.sonnesen.proposals.infrastructure.proposal.model.CreateProposalRequest;
import com.sonnesen.proposals.infrastructure.proposal.model.ProposalResponse;
import com.sonnesen.proposals.infrastructure.proposal.model.UpdateProposalRequest;
import com.sonnesen.proposals.infrastructure.proposal.presenter.ProposalApiPresenter;

@RestController
public class ProposalController implements ProposalApi {
    private final CreateProposalUseCase createProposalUseCase;
    private final UpdateProposalUseCase updateProposalUseCase;
    private final GetProposalByIdUseCase getProposalByIdUseCase;
    private final ListProposalsUseCase listProposalsUseCase;
    private final ApproveProposalUseCase approveProposalUseCase;
    private final RejectProposalUseCase rejectProposalUseCase;
    private final CancelProposalUseCase cancelProposalUseCase;

    public ProposalController(CreateProposalUseCase createProposalUseCase,
            UpdateProposalUseCase updateProposalUseCase,
            GetProposalByIdUseCase getProposalByIdUseCase,
            ListProposalsUseCase listProposalsUseCase,
            ApproveProposalUseCase approveProposalUseCase,
            RejectProposalUseCase rejectProposalUseCase,
            CancelProposalUseCase cancelProposalUseCase) {
        this.createProposalUseCase = Objects.requireNonNull(createProposalUseCase);
        this.updateProposalUseCase = Objects.requireNonNull(updateProposalUseCase);
        this.getProposalByIdUseCase = Objects.requireNonNull(getProposalByIdUseCase);
        this.listProposalsUseCase = Objects.requireNonNull(listProposalsUseCase);
        this.approveProposalUseCase = Objects.requireNonNull(approveProposalUseCase);
        this.rejectProposalUseCase = Objects.requireNonNull(rejectProposalUseCase);
        this.cancelProposalUseCase = Objects.requireNonNull(cancelProposalUseCase);
    }

    @Override
    public ResponseEntity<ProposalResponse> createProposal(final CreateProposalRequest request) {
        final var input = CreateProposalUseCaseInput.with(request.customerName(), request.amount(),
                request.termInMonths());
        final var output = createProposalUseCase.execute(input);
        return ResponseEntity.created(URI.create("/proposals/" + output.proposalId()))
                .body(ProposalApiPresenter.present(output.proposalId(), output.customerName(),
                        output.termInMonths(), output.amount(), output.status(), output.createdAt(),
                        output.updatedAt()));
    }

    @Override
    public Pagination<ProposalResponse> listProposals(final int page, final int perPage) {
        return listProposalsUseCase.execute(new Page(page, perPage))
                .mapItems(item -> ProposalApiPresenter.present(item.proposalId(),
                        item.customerName(), item.termInMonths(), item.amount(), item.status(),
                        item.createdAt(), item.updatedAt()));
    }

    @Override
    public ResponseEntity<ProposalResponse> getProposalById(final Long proposalId) {
        GetProposalByIdUseCaseOutput output = getProposalByIdUseCase.execute(proposalId);
        return ResponseEntity.ok(ProposalApiPresenter.present(output.proposalId(),
                output.customerName(), output.termInMonths(), output.amount(), output.status(),
                output.createdAt(), output.updatedAt()));
    }

    @Override
    public ResponseEntity<ProposalResponse> updateProposal(final Long proposalId,
            final UpdateProposalRequest request) {
        final var input = UpdateProposalUseCaseInput.with(proposalId, request.customerName(),
                request.amount(), request.termInMonths());
        final var output = updateProposalUseCase.execute(input);
        return ResponseEntity.ok(ProposalApiPresenter.present(output.proposalId(),
                output.customerName(), output.termInMonths(), output.amount(), output.status(),
                output.createdAt(), output.updatedAt()));
    }

    @Override
    public ResponseEntity<Void> approveProposal(final Long proposalId) {
        approveProposalUseCase.execute(proposalId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> rejectProposal(final Long proposalId) {
        rejectProposalUseCase.execute(proposalId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> cancelProposal(final Long proposalId) {
        cancelProposalUseCase.execute(proposalId);
        return ResponseEntity.noContent().build();
    }

}
