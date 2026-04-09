package com.sonnesen.proposals.infrastructure.proposal.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProposalRepository extends JpaRepository<ProposalJpaEntity, Long> {

}
