package com.sonnesen.proposals.infrastructure.proposal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.sonnesen.proposals.TestcontainersConfiguration;
import com.sonnesen.proposals.domain.pagination.Page;
import com.sonnesen.proposals.domain.pagination.Pagination;
import com.sonnesen.proposals.domain.proposal.Proposal;
import com.sonnesen.proposals.domain.proposal.ProposalStatus;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalJpaEntity;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalRepository;

@Import(TestcontainersConfiguration.class)
@DataJpaTest
@DisplayName("ProposalDatabaseGateway Tests")
class ProposalDatabaseGatewayTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProposalRepository proposalRepository;

    private ProposalDatabaseGateway gateway;

    @BeforeEach
    void setUp() {
        gateway = new ProposalDatabaseGateway(proposalRepository);
    }

    @Test
    @DisplayName("Should create proposal successfully")
    void shouldCreateProposalSuccessfully() {
        // Given
        Proposal newProposal = Proposal.newProposal("John Doe", new BigDecimal("10000.00"), 12);

        // When
        Proposal createdProposal = gateway.create(newProposal);

        // Then
        assertAll(
                () -> assertNotNull(createdProposal.getProposalId()),
                () -> assertEquals("John Doe", createdProposal.getCustomerName()),
                () -> assertEquals(new BigDecimal("10000.00"), createdProposal.getAmount()),
                () -> assertEquals(12, createdProposal.getTermInMonths()),
                () -> assertEquals(ProposalStatus.IN_PROGRESS, createdProposal.getStatus()),
                () -> assertNotNull(createdProposal.getCreatedAt()),
                () -> assertNotNull(createdProposal.getUpdatedAt()));

        // Verify in database
        Optional<ProposalJpaEntity> savedEntity = proposalRepository.findById(createdProposal.getProposalId());
        assertTrue(savedEntity.isPresent());
        assertEquals("John Doe", savedEntity.get().getCustomerName());
    }

    @Test
    @DisplayName("Should update proposal successfully")
    void shouldUpdateProposalSuccessfully() {
        // Given
        ProposalJpaEntity entity = new ProposalJpaEntity();
        entity.setCustomerName("John Doe");
        entity.setAmount(new BigDecimal("10000.00"));
        entity.setTermInMonths(12);
        entity.setStatus(ProposalStatus.IN_PROGRESS);
        entity.setCreatedAt(Instant.now());
        entity.setUpdatedAt(Instant.now());
        ProposalJpaEntity savedEntity = entityManager.persistAndFlush(entity);

        Proposal existingProposal = savedEntity.toDomain();
        existingProposal.update("Jane Smith", new BigDecimal("15000.00"), 24);

        // When
        Proposal updatedProposal = gateway.update(existingProposal);

        // Then
        assertAll(
                () -> assertEquals(savedEntity.getId(), updatedProposal.getProposalId()),
                () -> assertEquals("Jane Smith", updatedProposal.getCustomerName()),
                () -> assertEquals(new BigDecimal("15000.00"), updatedProposal.getAmount()),
                () -> assertEquals(24, updatedProposal.getTermInMonths()),
                () -> assertEquals(ProposalStatus.IN_PROGRESS, updatedProposal.getStatus()));

        // Verify in database
        Optional<ProposalJpaEntity> reloadedEntity = proposalRepository.findById(updatedProposal.getProposalId());
        assertTrue(reloadedEntity.isPresent());
        assertEquals("Jane Smith", reloadedEntity.get().getCustomerName());
        assertEquals(new BigDecimal("15000.00"), reloadedEntity.get().getAmount());
        assertEquals(24, reloadedEntity.get().getTermInMonths());
    }

    @Test
    @DisplayName("Should get proposal by ID successfully")
    void shouldGetProposalByIdSuccessfully() {
        // Given
        ProposalJpaEntity entity = new ProposalJpaEntity();
        entity.setCustomerName("John Doe");
        entity.setAmount(new BigDecimal("10000.00"));
        entity.setTermInMonths(12);
        entity.setStatus(ProposalStatus.IN_PROGRESS);
        entity.setCreatedAt(Instant.now());
        entity.setUpdatedAt(Instant.now());
        ProposalJpaEntity savedEntity = entityManager.persistAndFlush(entity);

        // When
        Optional<Proposal> foundProposal = gateway.getById(savedEntity.getId());

        // Then
        assertTrue(foundProposal.isPresent());
        Proposal proposal = foundProposal.get();
        assertAll(
                () -> assertEquals(savedEntity.getId(), proposal.getProposalId()),
                () -> assertEquals("John Doe", proposal.getCustomerName()),
                () -> assertEquals(new BigDecimal("10000.00"), proposal.getAmount()),
                () -> assertEquals(12, proposal.getTermInMonths()),
                () -> assertEquals(ProposalStatus.IN_PROGRESS, proposal.getStatus()));
    }

    @Test
    @DisplayName("Should return empty when proposal not found")
    void shouldReturnEmptyWhenProposalNotFound() {
        // When
        Optional<Proposal> foundProposal = gateway.getById(999L);

        // Then
        assertTrue(foundProposal.isEmpty());
    }

    @Test
    @DisplayName("Should list proposals with pagination")
    void shouldListProposalsWithPagination() {
        // Given - Create multiple proposals
        for (int i = 1; i <= 15; i++) {
            ProposalJpaEntity entity = new ProposalJpaEntity();
            entity.setCustomerName("Customer " + i);
            entity.setAmount(new BigDecimal(String.valueOf(1000 * i)));
            entity.setTermInMonths(12 + i);
            entity.setStatus(ProposalStatus.IN_PROGRESS);
            entity.setCreatedAt(Instant.now());
            entity.setUpdatedAt(Instant.now());
            entityManager.persist(entity);
        }
        entityManager.flush();

        // When - First page
        Page firstPage = new Page(0, 10);
        Pagination<Proposal> firstResult = gateway.list(firstPage);

        // Then - First page
        assertAll(
                () -> assertEquals(0, firstResult.currentPage()),
                () -> assertEquals(10, firstResult.perPage()),
                () -> assertEquals(2, firstResult.totalPages()),
                () -> assertEquals(15L, firstResult.totalItems()),
                () -> assertEquals(10, firstResult.items().size()));

        // When - Second page
        Page secondPage = new Page(1, 10);
        Pagination<Proposal> secondResult = gateway.list(secondPage);

        // Then - Second page
        assertAll(
                () -> assertEquals(1, secondResult.currentPage()),
                () -> assertEquals(10, secondResult.perPage()),
                () -> assertEquals(2, secondResult.totalPages()),
                () -> assertEquals(15L, secondResult.totalItems()),
                () -> assertEquals(5, secondResult.items().size()));
    }

    @Test
    @DisplayName("Should return empty list when no proposals exist")
    void shouldReturnEmptyListWhenNoProposalsExist() {
        // When
        Page page = new Page(0, 10);
        Pagination<Proposal> result = gateway.list(page);

        // Then
        assertAll(
                () -> assertEquals(0, result.currentPage()),
                () -> assertEquals(10, result.perPage()),
                () -> assertEquals(0, result.totalPages()),
                () -> assertEquals(0L, result.totalItems()),
                () -> assertTrue(result.items().isEmpty()));
    }

    @Test
    @DisplayName("Should handle proposal status changes")
    void shouldHandleProposalStatusChanges() {
        // Given
        ProposalJpaEntity entity = new ProposalJpaEntity();
        entity.setCustomerName("John Doe");
        entity.setAmount(new BigDecimal("10000.00"));
        entity.setTermInMonths(12);
        entity.setStatus(ProposalStatus.IN_PROGRESS);
        entity.setCreatedAt(Instant.now());
        entity.setUpdatedAt(Instant.now());
        entity = entityManager.persistAndFlush(entity);

        Proposal proposal = entity.toDomain();

        // When - Approve proposal
        proposal.approve();
        Proposal approvedProposal = gateway.update(proposal);

        // Then
        assertEquals(ProposalStatus.APPROVED, approvedProposal.getStatus());

        // Verify in database
        Optional<ProposalJpaEntity> savedEntity = proposalRepository.findById(approvedProposal.getProposalId());
        assertTrue(savedEntity.isPresent());
        assertEquals(ProposalStatus.APPROVED, savedEntity.get().getStatus());
    }
}