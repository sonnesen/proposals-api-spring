package com.sonnesen.proposals.infrastructure.proposal;

import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import com.sonnesen.proposals.application.proposal.gateway.ProposalGateway;
import com.sonnesen.proposals.domain.pagination.Page;
import com.sonnesen.proposals.domain.pagination.Pagination;
import com.sonnesen.proposals.domain.proposal.Proposal;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalJpaEntity;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalRepository;

@Component
public class ProposalDatabaseGateway implements ProposalGateway {
    private final ProposalRepository proposalRepository;

    public ProposalDatabaseGateway(ProposalRepository proposalRepository) {
        Objects.requireNonNull(proposalRepository);
        this.proposalRepository = proposalRepository;
    }

    @Override
    public Proposal create(Proposal newProposal) {
        return save(newProposal);
    }

    @Override
    public Optional<Proposal> getById(Long id) {
        return proposalRepository.findById(id).map(ProposalJpaEntity::toDomain);
    }

    @Override
    public Pagination<Proposal> list(Page page) {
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
    public Proposal update(Proposal proposal) {
        return save(proposal);
    }

    private Proposal save(Proposal proposal) {
        return proposalRepository.save(ProposalJpaEntity.from(proposal)).toDomain();
    }

}
