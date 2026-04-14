package com.sonnesen.proposals.infrastructure.proposal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import com.sonnesen.proposals.application.proposal.shared.pagination.Page;
import com.sonnesen.proposals.domain.proposal.Proposal;
import com.sonnesen.proposals.domain.proposal.ProposalStatus;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalJpaEntity;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalRepository;

@ActiveProfiles("test")
@DataJpaTest
@Testcontainers
@DisplayName("ProposalDatabaseGateway Tests")
class ProposalDatabaseGatewayIT {

    private static final String DEFAULT_CUSTOMER_NAME = "John Doe";
    private static final String UPDATED_CUSTOMER_NAME = "Jane Smith";
    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal("10000.00");
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal("15000.00");
    private static final int DEFAULT_TERM_IN_MONTHS = 12;
    private static final int UPDATED_TERM_IN_MONTHS = 24;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final ProposalStatus DEFAULT_STATUS = ProposalStatus.IN_PROGRESS;

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgresContainer = new PostgreSQLContainer("postgres:17");

    @Autowired
    TestEntityManager entityManager;

    @Autowired
    ProposalRepository proposalRepository;

    ProposalDatabaseGateway gateway;

    @BeforeEach
    void setUp() {
        gateway = new ProposalDatabaseGateway(proposalRepository);
    }

    @Test
    @DisplayName("Should create proposal successfully")
    void shouldCreateProposalSuccessfully() {
        // Given
        final var newProposal =
                Proposal.newProposal(DEFAULT_CUSTOMER_NAME, DEFAULT_AMOUNT, DEFAULT_TERM_IN_MONTHS);

        // When
        final var createdProposal = gateway.create(newProposal);

        // Then
        assertProposal(createdProposal, createdProposal.getProposalId(), DEFAULT_CUSTOMER_NAME,
                DEFAULT_AMOUNT, DEFAULT_TERM_IN_MONTHS, DEFAULT_STATUS);

        // Verify in database
        final var savedEntity = proposalRepository.findById(createdProposal.getProposalId());

        assertThat(savedEntity).isPresent();
        assertProposalEntity(savedEntity.get(), createdProposal.getProposalId(),
                DEFAULT_CUSTOMER_NAME, DEFAULT_AMOUNT, DEFAULT_TERM_IN_MONTHS, DEFAULT_STATUS);
    }

    @Test
    @DisplayName("Should update proposal successfully")
    void shouldUpdateProposalSuccessfully() {
        // Given
        final var savedEntity = persistProposal(DEFAULT_CUSTOMER_NAME, DEFAULT_AMOUNT,
                DEFAULT_TERM_IN_MONTHS, DEFAULT_STATUS);

        final var existingProposal = savedEntity.toDomain();
        existingProposal.update(UPDATED_CUSTOMER_NAME, UPDATED_AMOUNT, UPDATED_TERM_IN_MONTHS);

        // When
        final var updatedProposal = gateway.update(existingProposal);

        // Then
        assertProposal(updatedProposal, savedEntity.getId(), UPDATED_CUSTOMER_NAME, UPDATED_AMOUNT,
                UPDATED_TERM_IN_MONTHS, DEFAULT_STATUS);

        // Verify in database
        final var reloadedEntity = proposalRepository.findById(updatedProposal.getProposalId());
        assertThat(reloadedEntity).isPresent();
        assertProposalEntity(reloadedEntity.get(), savedEntity.getId(), UPDATED_CUSTOMER_NAME,
                UPDATED_AMOUNT, UPDATED_TERM_IN_MONTHS, DEFAULT_STATUS);
    }

    @Test
    @DisplayName("Should get proposal by ID successfully")
    void shouldGetProposalByIdSuccessfully() {
        // Given
        final var savedEntity = persistProposal(DEFAULT_CUSTOMER_NAME, DEFAULT_AMOUNT,
                DEFAULT_TERM_IN_MONTHS, DEFAULT_STATUS);

        // When
        final var foundProposal = gateway.getById(savedEntity.getId());

        // Then
        assertThat(foundProposal).hasValueSatisfying(
                proposal -> assertProposal(proposal, savedEntity.getId(), DEFAULT_CUSTOMER_NAME,
                        DEFAULT_AMOUNT, DEFAULT_TERM_IN_MONTHS, DEFAULT_STATUS));
    }

    @Test
    @DisplayName("Should return empty when proposal not found")
    void shouldReturnEmptyWhenProposalNotFound() {
        // When
        final var foundProposal = gateway.getById(999L);

        // Then
        assertThat(foundProposal).isEmpty();
    }

    @Test
    @DisplayName("Should list proposals with pagination")
    void shouldListProposalsWithPagination() {
        // Given - Create multiple proposals
        for (int i = 1; i <= 15; i++) {
            entityManager.persist(
                    newProposalEntity("Customer " + i, new BigDecimal(String.valueOf(1000 * i)),
                            DEFAULT_TERM_IN_MONTHS + i, DEFAULT_STATUS));
        }

        entityManager.flush();

        // When - First page
        final var firstPage = new Page(0, DEFAULT_PAGE_SIZE);
        final var firstResult = gateway.list(firstPage);

        // Then - First page
        assertPagination(firstResult, 0, DEFAULT_PAGE_SIZE, 2, 15L, DEFAULT_PAGE_SIZE);

        // When - Second page
        final var secondPage = new Page(1, DEFAULT_PAGE_SIZE);
        final var secondResult = gateway.list(secondPage);

        // Then - Second page
        assertPagination(secondResult, 1, DEFAULT_PAGE_SIZE, 2, 15L, 5);
    }

    @Test
    @DisplayName("Should return empty list when no proposals exist")
    void shouldReturnEmptyListWhenNoProposalsExist() {
        // When
        final var page = new Page(0, DEFAULT_PAGE_SIZE);
        final var result = gateway.list(page);

        // Then
        assertPagination(result, 0, DEFAULT_PAGE_SIZE, 0, 0L, 0);
    }

    @Test
    @DisplayName("Should handle proposal status changes")
    void shouldHandleProposalStatusChanges() {
        // Given
        final var entity = persistProposal(DEFAULT_CUSTOMER_NAME, DEFAULT_AMOUNT,
                DEFAULT_TERM_IN_MONTHS, DEFAULT_STATUS);

        final var proposal = entity.toDomain();

        // When - Approve proposal
        proposal.approve();
        final var approvedProposal = gateway.update(proposal);

        // Then
        assertThat(approvedProposal.getStatus()).isEqualTo(ProposalStatus.APPROVED);

        // Verify in database
        final var savedEntity = proposalRepository.findById(approvedProposal.getProposalId());

        assertThat(savedEntity).isPresent();
        assertThat(savedEntity.get().getStatus()).isEqualTo(ProposalStatus.APPROVED);
    }

    private ProposalJpaEntity persistProposal(final String customerName, final BigDecimal amount,
            final int termInMonths, final ProposalStatus status) {
        return entityManager
                .persistAndFlush(newProposalEntity(customerName, amount, termInMonths, status));
    }

    private ProposalJpaEntity newProposalEntity(final String customerName, final BigDecimal amount,
            final int termInMonths, final ProposalStatus status) {
        final var now = Instant.now();
        final var entity = new ProposalJpaEntity();
        entity.setCustomerName(customerName);
        entity.setAmount(amount);
        entity.setTermInMonths(termInMonths);
        entity.setStatus(status);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

    private void assertProposal(final Proposal proposal, final Long proposalId,
            final String customerName, final BigDecimal amount, final int termInMonths,
            final ProposalStatus status) {
        assertAll(() -> assertThat(proposal.getProposalId()).isEqualTo(proposalId),
                () -> assertThat(proposal.getCustomerName()).isEqualTo(customerName),
                () -> assertThat(proposal.getAmount()).isEqualByComparingTo(amount),
                () -> assertThat(proposal.getTermInMonths()).isEqualTo(termInMonths),
                () -> assertThat(proposal.getStatus()).isEqualTo(status),
                () -> assertThat(proposal.getCreatedAt()).isNotNull(),
                () -> assertThat(proposal.getUpdatedAt()).isNotNull());
    }

    private void assertProposalEntity(final ProposalJpaEntity entity, final Long proposalId,
            final String customerName, final BigDecimal amount, final int termInMonths,
            final ProposalStatus status) {
        assertAll(() -> assertThat(entity.getId()).isEqualTo(proposalId),
                () -> assertThat(entity.getCustomerName()).isEqualTo(customerName),
                () -> assertThat(entity.getAmount()).isEqualByComparingTo(amount),
                () -> assertThat(entity.getTermInMonths()).isEqualTo(termInMonths),
                () -> assertThat(entity.getStatus()).isEqualTo(status),
                () -> assertThat(entity.getCreatedAt()).isNotNull(),
                () -> assertThat(entity.getUpdatedAt()).isNotNull());
    }

    private void assertPagination(
            final com.sonnesen.proposals.application.proposal.shared.pagination.Pagination<Proposal> pagination,
            final int currentPage, final int perPage, final int totalPages, final long totalItems,
            final int itemCount) {
        assertAll(() -> assertThat(pagination.currentPage()).isEqualTo(currentPage),
                () -> assertThat(pagination.perPage()).isEqualTo(perPage),
                () -> assertThat(pagination.totalPages()).isEqualTo(totalPages),
                () -> assertThat(pagination.totalItems()).isEqualTo(totalItems),
                () -> assertThat(pagination.items()).hasSize(itemCount));
    }
}
