package com.sonnesen.proposals.infrastructure.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sonnesen.proposals.TestObjectMapperConfig;
import com.sonnesen.proposals.infrastructure.proposal.model.CreateProposalRequest;
import com.sonnesen.proposals.infrastructure.proposal.model.UpdateProposalRequest;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@Import(TestObjectMapperConfig.class)
@DisplayName("ProposalController Integration Tests")
class ProposalControllerIT {

    private static final String PROPOSALS_ENDPOINT = "/proposals";
    private static final String IN_PROGRESS = "IN_PROGRESS";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgresContainer = new PostgreSQLContainer("postgres:17");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    @DisplayName("Should create proposal successfully")
    void shouldCreateProposalSuccessfully() throws Exception {
        // Given
        final var request = new CreateProposalRequest("John Doe", new BigDecimal("10000.00"), 12);

        // When
        final var response = createProposal(request);
        final var createdProposalId = extractProposalId(response);

        // Then
        response.andExpect(
                header().string("Location", PROPOSALS_ENDPOINT + "/" + createdProposalId));
        assertProposalPayload(response, createdProposalId, "John Doe", 10000.00, 12, IN_PROGRESS);
    }

    @Test
    @DisplayName("Should return bad request when creating proposal with invalid data")
    void shouldReturnBadRequestWhenCreatingProposalWithInvalidData() throws Exception {
        // Given
        final var request = new CreateProposalRequest("", new BigDecimal("-1000.00"), 70);

        // When & Then
        mockMvc.perform(post(PROPOSALS_ENDPOINT).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get proposal by ID successfully")
    void shouldGetProposalByIdSuccessfully() throws Exception {
        // Given
        final var proposalId = createDefaultProposalAndReturnId();

        // When & Then
        final var response = mockMvc.perform(get(PROPOSALS_ENDPOINT + "/{id}", proposalId))
                .andExpect(status().isOk());

        assertProposalPayload(response, proposalId, "John Doe", 10000.00, 12, IN_PROGRESS);
    }

    @Test
    @DisplayName("Should return not found when proposal does not exist")
    void shouldReturnNotFoundWhenProposalDoesNotExist() throws Exception {
        // Given
        final var proposalId = 999L;

        // When & Then
        mockMvc.perform(get(PROPOSALS_ENDPOINT + "/{id}", proposalId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should update proposal successfully")
    void shouldUpdateProposalSuccessfully() throws Exception {
        // Given
        final var proposalId = createDefaultProposalAndReturnId();
        final var request = new UpdateProposalRequest("Jane Smith", new BigDecimal("15000.00"), 24);

        // When & Then
        final var response = mockMvc
                .perform(put(PROPOSALS_ENDPOINT + "/{id}", proposalId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        assertProposalPayload(response, proposalId, "Jane Smith", 15000.00, 24, IN_PROGRESS);
    }

    @ParameterizedTest
    @ValueSource(strings = {"approve", "reject", "cancel"})
    @DisplayName("Should handle proposal actions successfully")
    void shouldHandleProposalActionsSuccessfully(String action) throws Exception {
        // Given
        final var proposalId = createDefaultProposalAndReturnId();

        // When & Then
        mockMvc.perform(patch(PROPOSALS_ENDPOINT + "/{id}/" + action, proposalId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should list proposals successfully")
    void shouldListProposalsSuccessfully() throws Exception {
        // Given
        createDefaultProposalAndReturnId();

        // When & Then
        mockMvc.perform(get(PROPOSALS_ENDPOINT).param("page", "0").param("size", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items").isNotEmpty())
                .andExpect(jsonPath("$.currentPage").value(0))
                .andExpect(jsonPath("$.perPage").value(10))
                .andExpect(jsonPath("$.totalPages").isNumber())
                .andExpect(jsonPath("$.totalItems").isNumber());
    }

    private long createDefaultProposalAndReturnId() throws Exception {
        final var response = createProposal(
                new CreateProposalRequest("John Doe", new BigDecimal("10000.00"), 12));
        return extractProposalId(response);
    }

    private ResultActions createProposal(CreateProposalRequest request) throws Exception {
        return mockMvc
                .perform(post(PROPOSALS_ENDPOINT).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    private long extractProposalId(ResultActions response) throws Exception {
        final var content = response.andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(content).path("proposal_id").asLong();
    }

    private void assertProposalPayload(ResultActions response, long proposalId, String customerName,
            double amount, int termInMonths, String proposalStatus) throws Exception {
        response.andExpect(jsonPath("$.proposal_id").value(proposalId))
                .andExpect(jsonPath("$.customer_name").value(customerName))
                .andExpect(jsonPath("$.amount").value(amount))
                .andExpect(jsonPath("$.term_in_months").value(termInMonths))
                .andExpect(jsonPath("$.proposal_status").value(proposalStatus));
    }
}
