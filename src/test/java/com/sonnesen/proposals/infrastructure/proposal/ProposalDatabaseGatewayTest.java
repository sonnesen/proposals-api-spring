package com.sonnesen.proposals.infrastructure.proposal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.sonnesen.proposals.domain.proposal.Proposal;
import com.sonnesen.proposals.domain.proposal.ProposalStatus;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalJpaEntity;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalRepository;

@DisplayName("ProposalDatabaseGateway Unit Tests")
@ExtendWith(MockitoExtension.class)
class ProposalDatabaseGatewayTest {

    @InjectMocks
    ProposalDatabaseGateway gateway;

    @Mock
    ProposalRepository proposalRepository;

    @Test
    @DisplayName("Should throw NullPointerException when create proposal with null proposal")
    void shouldThrowNullPointerExceptionWhenCreateProposalWithNullProposal() {
        final Proposal proposal = null;

        assertThatThrownBy(() -> gateway.create(proposal)).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should create proposal successfully")
    void shouldCreateProposalSuccessfully() {
        final var givenProposal =
                Proposal.newProposal("John Doe", new java.math.BigDecimal("10000.00"), 12);

        when(proposalRepository.save(any(ProposalJpaEntity.class))).thenAnswer(invocation -> {
            ProposalJpaEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        final var createdProposal = gateway.create(givenProposal);

        assertThat(createdProposal).isNotNull();
        assertThat(createdProposal.getProposalId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should get proposal by ID successfully")
    void shouldGetProposalByIdSuccessfully() {
        final var proposalId = 1L;
        final var proposalEntity = new ProposalJpaEntity();
        proposalEntity.setId(proposalId);
        proposalEntity.setCustomerName("John Doe");
        proposalEntity.setAmount(new BigDecimal("10000.00"));
        proposalEntity.setTermInMonths(12);
        proposalEntity.setStatus(ProposalStatus.IN_PROGRESS);

        when(proposalRepository.findById(proposalId)).thenReturn(Optional.of(proposalEntity));

        final var retrievedProposal = gateway.getById(proposalId);

        assertThat(retrievedProposal).isPresent();
        assertThat(retrievedProposal.get().getProposalId()).isEqualTo(proposalId);
        assertThat(retrievedProposal.get().getCustomerName()).isEqualTo("John Doe");
        assertThat(retrievedProposal.get().getAmount())
                .isEqualByComparingTo(new BigDecimal("10000.00"));
        assertThat(retrievedProposal.get().getTermInMonths()).isEqualTo(12);
        assertThat(retrievedProposal.get().getStatus()).isEqualTo(ProposalStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Should return empty when proposal not found by ID")
    void shouldReturnEmptyWhenProposalNotFoundById() {
        final var proposalId = 1L;

        when(proposalRepository.findById(proposalId)).thenReturn(Optional.empty());

        final var retrievedProposal = gateway.getById(proposalId);

        assertThat(retrievedProposal).isEmpty();
    }

    @Test
    @DisplayName("Should throw NullPointerException when call getById with null ID")
    void shouldThrowNullPointerExceptionWhenCallGetByIdWithNullId() {
        final Long proposalId = null;

        assertThatThrownBy(() -> gateway.getById(proposalId))
                .isInstanceOf(NullPointerException.class);
    }
}
