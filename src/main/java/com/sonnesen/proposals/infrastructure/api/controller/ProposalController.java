package com.sonnesen.proposals.infrastructure.api.controller;

import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.sonnesen.proposals.application.proposal.shared.pagination.Page;
import com.sonnesen.proposals.application.proposal.shared.pagination.Pagination;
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

    public ProposalController(final CreateProposalUseCase createProposalUseCase,
            final UpdateProposalUseCase updateProposalUseCase,
            final GetProposalByIdUseCase getProposalByIdUseCase,
            final ListProposalsUseCase listProposalsUseCase,
            final ApproveProposalUseCase approveProposalUseCase,
            final RejectProposalUseCase rejectProposalUseCase,
            final CancelProposalUseCase cancelProposalUseCase) {
        this.createProposalUseCase = Objects.requireNonNull(createProposalUseCase,
                "createProposalUseCase must not be null");
        this.updateProposalUseCase = Objects.requireNonNull(updateProposalUseCase,
                "updateProposalUseCase must not be null");
        this.getProposalByIdUseCase = Objects.requireNonNull(getProposalByIdUseCase,
                "getProposalByIdUseCase must not be null");
        this.listProposalsUseCase = Objects.requireNonNull(listProposalsUseCase,
                "listProposalsUseCase must not be null");
        this.approveProposalUseCase = Objects.requireNonNull(approveProposalUseCase,
                "approveProposalUseCase must not be null");
        this.rejectProposalUseCase = Objects.requireNonNull(rejectProposalUseCase,
                "rejectProposalUseCase must not be null");
        this.cancelProposalUseCase = Objects.requireNonNull(cancelProposalUseCase,
                "cancelProposalUseCase must not be null");
    }

    @Override
    public ResponseEntity<ProposalResponse> createProposal(final CreateProposalRequest request) {
        final var input = CreateProposalUseCaseInput.with(request.customerName(), request.amount(),
                request.termInMonths());
        final var output = createProposalUseCase.execute(input);
        final var location = UriComponentsBuilder.fromPath("/proposals/{id}")
                .buildAndExpand(output.proposalId())
                .toUri();
        return ResponseEntity.created(location)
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
