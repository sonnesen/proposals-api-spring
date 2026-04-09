package com.sonnesen.proposals.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sonnesen.proposals.TestcontainersConfiguration;
import com.sonnesen.proposals.infrastructure.proposal.model.CreateProposalRequest;
import com.sonnesen.proposals.infrastructure.proposal.model.UpdateProposalRequest;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalRepository;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(classes = com.sonnesen.proposals.infrastructure.Main.class, webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@DisplayName("Proposals API Integration Tests")
class ProposalIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private ProposalRepository proposalRepository;

        @BeforeEach
        void setUp() {
                proposalRepository.deleteAll();
        }

        @Test
        @DisplayName("Should complete full proposal lifecycle")
        @Transactional
        void shouldCompleteFullProposalLifecycle() throws Exception {
                // 1. Create a proposal
                CreateProposalRequest createRequest = new CreateProposalRequest(
                                "John Doe", new BigDecimal("10000.00"), 12);

                MvcResult createResult = mockMvc.perform(post("/proposals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createRequest)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.customer_name").value("John Doe"))
                                .andExpect(jsonPath("$.amount").value(10000.00))
                                .andExpect(jsonPath("$.term_in_months").value(12))
                                .andExpect(jsonPath("$.proposal_status").value("IN_PROGRESS"))
                                .andReturn();

                // Extract proposal ID
                String createResponseJson = createResult.getResponse().getContentAsString();
                JsonNode createResponseNode = objectMapper.readTree(createResponseJson);
                Long proposalId = createResponseNode.get("proposal_id").asLong();

                // 2. Get the created proposal
                mockMvc.perform(get("/proposals/{id}", proposalId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.proposal_id").value(proposalId))
                                .andExpect(jsonPath("$.customer_name").value("John Doe"))
                                .andExpect(jsonPath("$.amount").value(10000.00))
                                .andExpect(jsonPath("$.term_in_months").value(12))
                                .andExpect(jsonPath("$.proposal_status").value("IN_PROGRESS"));

                // 3. Update the proposal
                UpdateProposalRequest updateRequest = new UpdateProposalRequest(
                                "Jane Smith", new BigDecimal("15000.00"), 24);

                mockMvc.perform(put("/proposals/{id}", proposalId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.proposal_id").value(proposalId))
                                .andExpect(jsonPath("$.customer_name").value("Jane Smith"))
                                .andExpect(jsonPath("$.amount").value(15000.00))
                                .andExpect(jsonPath("$.term_in_months").value(24))
                                .andExpect(jsonPath("$.proposal_status").value("IN_PROGRESS"));

                // 4. List proposals
                mockMvc.perform(get("/proposals")
                                .param("page", "0")
                                .param("per_page", "10"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.items").isArray())
                                .andExpect(jsonPath("$.items").isNotEmpty())
                                .andExpect(jsonPath("$.totalItems").value(1));

                // 5. Approve the proposal
                mockMvc.perform(patch("/proposals/{id}/approve", proposalId))
                                .andExpect(status().isNoContent());

                // 6. Verify the proposal is approved
                mockMvc.perform(get("/proposals/{id}", proposalId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.proposal_status").value("APPROVED"));

                // 7. Try to update approved proposal (should fail)
                mockMvc.perform(put("/proposals/{id}", proposalId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should reject proposal successfully")
        @Transactional
        void shouldRejectProposalSuccessfully() throws Exception {
                // Create a proposal
                CreateProposalRequest createRequest = new CreateProposalRequest(
                                "John Doe", new BigDecimal("10000.00"), 12);

                MvcResult createResult = mockMvc.perform(post("/proposals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                String createResponseJson = createResult.getResponse().getContentAsString();
                JsonNode createResponseNode = objectMapper.readTree(createResponseJson);
                Long proposalId = createResponseNode.get("proposal_id").asLong();

                // Reject the proposal
                mockMvc.perform(patch("/proposals/{id}/reject", proposalId))
                                .andExpect(status().isNoContent());

                // Verify the proposal is rejected
                mockMvc.perform(get("/proposals/{id}", proposalId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.proposal_status").value("REJECTED"));
        }

        @Test
        @DisplayName("Should cancel proposal successfully")
        @Transactional
        void shouldCancelProposalSuccessfully() throws Exception {
                // Create a proposal
                CreateProposalRequest createRequest = new CreateProposalRequest(
                                "John Doe", new BigDecimal("10000.00"), 12);

                MvcResult createResult = mockMvc.perform(post("/proposals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                String createResponseJson = createResult.getResponse().getContentAsString();
                JsonNode createResponseNode = objectMapper.readTree(createResponseJson);
                Long proposalId = createResponseNode.get("proposal_id").asLong();

                // Cancel the proposal
                mockMvc.perform(patch("/proposals/{id}/cancel", proposalId))
                                .andExpect(status().isNoContent());

                // Verify the proposal is cancelled
                mockMvc.perform(get("/proposals/{id}", proposalId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.proposal_status").value("CANCELLED"));
        }

        @Test
        @DisplayName("Should return 404 for non-existent proposal")
        void shouldReturn404ForNonExistentProposal() throws Exception {
                mockMvc.perform(get("/proposals/{id}", 999L))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 400 for invalid proposal data")
        void shouldReturn400ForInvalidProposalData() throws Exception {
                CreateProposalRequest invalidRequest = new CreateProposalRequest(
                                "", new BigDecimal("-1000.00"), 70);

                mockMvc.perform(post("/proposals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(invalidRequest)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should handle multiple proposals creation and listing")
        @Transactional
        void shouldHandleMultipleProposalsCreationAndListing() throws Exception {
                // Create multiple proposals
                for (int i = 1; i <= 5; i++) {
                        CreateProposalRequest request = new CreateProposalRequest(
                                        "Customer " + i, new BigDecimal(String.valueOf(1000 * i)), 12 + i);

                        mockMvc.perform(post("/proposals")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(request)))
                                        .andExpect(status().isCreated());
                }

                // List all proposals
                mockMvc.perform(get("/proposals")
                                .param("page", "0")
                                .param("size", "10"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.totalItems").value(5))
                                .andExpect(jsonPath("$.items").isArray())
                                .andExpect(jsonPath("$.items.length()").value(5));

                // Test pagination
                mockMvc.perform(get("/proposals")
                                .param("page", "0")
                                .param("per_page", "3"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.perPage").value(3))
                                .andExpect(jsonPath("$.items.length()").value(3));

                mockMvc.perform(get("/proposals")
                                .param("page", "1")
                                .param("per_page", "3"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.perPage").value(3))
                                .andExpect(jsonPath("$.items.length()").value(2));
        }
}