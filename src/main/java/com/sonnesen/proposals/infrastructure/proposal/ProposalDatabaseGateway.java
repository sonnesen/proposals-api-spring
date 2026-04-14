package com.sonnesen.proposals.infrastructure.proposal;

import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import com.sonnesen.proposals.application.proposal.gateway.ProposalGateway;
import com.sonnesen.proposals.application.proposal.shared.pagination.Page;
import com.sonnesen.proposals.application.proposal.shared.pagination.Pagination;
import com.sonnesen.proposals.domain.proposal.Proposal;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalJpaEntity;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalRepository;

@Component
public class ProposalDatabaseGateway implements ProposalGateway {

    private final ProposalRepository proposalRepository;

    public ProposalDatabaseGateway(final ProposalRepository proposalRepository) {
        this.proposalRepository = Objects.requireNonNull(proposalRepository, "proposalRepository must not be null");
    }

    @Override
    public Proposal create(final Proposal newProposal) {
        return save(newProposal);
    }

    @Override
    public Optional<Proposal> getById(final Long proposalId) {
        Objects.requireNonNull(proposalId, "proposalId must not be null");
        return proposalRepository.findById(proposalId).map(ProposalJpaEntity::toDomain);
    }

    @Override
    public Pagination<Proposal> list(final Page page) {
        Objects.requireNonNull(page, "page must not be null");
        final var pageRequest = PageRequest.of(page.currentPage(), page.perPage());
        final var proposalsPage = proposalRepository.findAll(pageRequest);
        return new Pagination<>(
                proposalsPage.getNumber(),
                proposalsPage.getSize(),
                proposalsPage.getTotalPages(),
                proposalsPage.getTotalElements(),
                proposalsPage.stream().map(ProposalJpaEntity::toDomain).toList());
    }

    @Override
    public Proposal update(final Proposal proposal) {
        return save(proposal);
    }

    private Proposal save(final Proposal proposal) {
        Objects.requireNonNull(proposal, "proposal must not be null");
        final var proposalEntity = Objects.requireNonNull(ProposalJpaEntity.from(proposal),
                "proposalEntity must not be null");
        return proposalRepository.save(proposalEntity).toDomain();
    }

}
