package com.sonnesen.proposals.infrastructure.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sonnesen.proposals.application.proposal.usecase.approve.ApproveProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.cancel.CancelProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.create.CreateProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.create.CreateProposalUseCaseInput;
import com.sonnesen.proposals.application.proposal.usecase.create.CreateProposalUseCaseOutput;
import com.sonnesen.proposals.application.proposal.usecase.get.GetProposalByIdUseCase;
import com.sonnesen.proposals.application.proposal.usecase.get.GetProposalByIdUseCaseOutput;
import com.sonnesen.proposals.application.proposal.usecase.list.ListProposalsUseCase;
import com.sonnesen.proposals.application.proposal.usecase.list.ListProposalsUseCaseOutput;
import com.sonnesen.proposals.application.proposal.usecase.reject.RejectProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.update.UpdateProposalUseCase;
import com.sonnesen.proposals.application.proposal.usecase.update.UpdateProposalUseCaseInput;
import com.sonnesen.proposals.application.proposal.usecase.update.UpdateProposalUseCaseOutput;
import com.sonnesen.proposals.domain.exception.NotFoundException;
import com.sonnesen.proposals.domain.pagination.Page;
import com.sonnesen.proposals.domain.pagination.Pagination;
import com.sonnesen.proposals.infrastructure.api.controller.ProposalController;
import com.sonnesen.proposals.infrastructure.proposal.model.CreateProposalRequest;
import com.sonnesen.proposals.infrastructure.proposal.model.UpdateProposalRequest;

@WebMvcTest(ProposalController.class)
@DisplayName("ProposalController Integration Tests")
class ProposalControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private CreateProposalUseCase createProposalUseCase;

        @MockitoBean
        private UpdateProposalUseCase updateProposalUseCase;

        @MockitoBean
        private GetProposalByIdUseCase getProposalByIdUseCase;

        @MockitoBean
        private ListProposalsUseCase listProposalsUseCase;

        @MockitoBean
        private ApproveProposalUseCase approveProposalUseCase;

        @MockitoBean
        private RejectProposalUseCase rejectProposalUseCase;

        @MockitoBean
        private CancelProposalUseCase cancelProposalUseCase;

        @Test
        @DisplayName("Should create proposal successfully")
        void shouldCreateProposalSuccessfully() throws Exception {
                // Given
                CreateProposalRequest request = new CreateProposalRequest(
                                "John Doe", new BigDecimal("10000.00"), 12);

                Instant now = Instant.now();
                CreateProposalUseCaseOutput output = new CreateProposalUseCaseOutput(
                                1L, "John Doe", new BigDecimal("10000.00"), 12, "IN_PROGRESS", now, now);

                when(createProposalUseCase.execute(any(CreateProposalUseCaseInput.class)))
                                .thenReturn(output);

                // When & Then
                mockMvc.perform(post("/proposals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(header().string("Location", "/proposals/1"))
                                .andExpect(jsonPath("$.proposal_id").value(1))
                                .andExpect(jsonPath("$.customer_name").value("John Doe"))
                                .andExpect(jsonPath("$.amount").value(10000.00))
                                .andExpect(jsonPath("$.term_in_months").value(12))
                                .andExpect(jsonPath("$.proposal_status").value("IN_PROGRESS"));

                verify(createProposalUseCase, times(1)).execute(any(CreateProposalUseCaseInput.class));
        }

        @Test
        @DisplayName("Should return bad request when creating proposal with invalid data")
        void shouldReturnBadRequestWhenCreatingProposalWithInvalidData() throws Exception {
                // Given
                CreateProposalRequest request = new CreateProposalRequest(
                                "", new BigDecimal("-1000.00"), 70);

                // When & Then
                mockMvc.perform(post("/proposals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(createProposalUseCase, never()).execute(any(CreateProposalUseCaseInput.class));
        }

        @Test
        @DisplayName("Should get proposal by ID successfully")
        void shouldGetProposalByIdSuccessfully() throws Exception {
                // Given
                Long proposalId = 1L;
                Instant now = Instant.now();
                GetProposalByIdUseCaseOutput output = new GetProposalByIdUseCaseOutput(
                                proposalId, "John Doe", "IN_PROGRESS", new BigDecimal("10000.00"), 12, now, now);

                when(getProposalByIdUseCase.execute(proposalId)).thenReturn(output);

                // When & Then
                mockMvc.perform(get("/proposals/{id}", proposalId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.proposal_id").value(1))
                                .andExpect(jsonPath("$.customer_name").value("John Doe"))
                                .andExpect(jsonPath("$.amount").value(10000.00))
                                .andExpect(jsonPath("$.term_in_months").value(12))
                                .andExpect(jsonPath("$.proposal_status").value("IN_PROGRESS"));

                verify(getProposalByIdUseCase, times(1)).execute(proposalId);
        }

        @Test
        @DisplayName("Should return not found when proposal does not exist")
        void shouldReturnNotFoundWhenProposalDoesNotExist() throws Exception {
                // Given
                Long proposalId = 999L;
                when(getProposalByIdUseCase.execute(proposalId))
                                .thenThrow(new NotFoundException("Proposal with ID 999 not found"));

                // When & Then
                mockMvc.perform(get("/proposals/{id}", proposalId))
                                .andExpect(status().isNotFound());

                verify(getProposalByIdUseCase, times(1)).execute(proposalId);
        }

        @Test
        @DisplayName("Should update proposal successfully")
        void shouldUpdateProposalSuccessfully() throws Exception {
                // Given
                Long proposalId = 1L;
                UpdateProposalRequest request = new UpdateProposalRequest(
                                "Jane Smith", new BigDecimal("15000.00"), 24);

                Instant now = Instant.now();
                UpdateProposalUseCaseOutput output = new UpdateProposalUseCaseOutput(
                                proposalId, "Jane Smith", new BigDecimal("15000.00"), 24, "IN_PROGRESS", now, now);

                when(updateProposalUseCase.execute(any(UpdateProposalUseCaseInput.class)))
                                .thenReturn(output);

                // When & Then
                mockMvc.perform(put("/proposals/{id}", proposalId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.proposal_id").value(1))
                                .andExpect(jsonPath("$.customer_name").value("Jane Smith"))
                                .andExpect(jsonPath("$.amount").value(15000.00))
                                .andExpect(jsonPath("$.term_in_months").value(24))
                                .andExpect(jsonPath("$.proposal_status").value("IN_PROGRESS"));

                verify(updateProposalUseCase, times(1)).execute(any(UpdateProposalUseCaseInput.class));
        }

        @Test
        @DisplayName("Should approve proposal successfully")
        void shouldApproveProposalSuccessfully() throws Exception {
                // Given
                Long proposalId = 1L;
                doNothing().when(approveProposalUseCase).execute(proposalId);

                // When & Then
                mockMvc.perform(patch("/proposals/{id}/approve", proposalId))
                                .andExpect(status().isNoContent());

                verify(approveProposalUseCase, times(1)).execute(proposalId);
        }

        @Test
        @DisplayName("Should reject proposal successfully")
        void shouldRejectProposalSuccessfully() throws Exception {
                // Given
                Long proposalId = 1L;
                doNothing().when(rejectProposalUseCase).execute(proposalId);

                // When & Then
                mockMvc.perform(patch("/proposals/{id}/reject", proposalId))
                                .andExpect(status().isNoContent());

                verify(rejectProposalUseCase, times(1)).execute(proposalId);
        }

        @Test
        @DisplayName("Should cancel proposal successfully")
        void shouldCancelProposalSuccessfully() throws Exception {
                // Given
                Long proposalId = 1L;
                doNothing().when(cancelProposalUseCase).execute(proposalId);

                // When & Then
                mockMvc.perform(patch("/proposals/{id}/cancel", proposalId))
                                .andExpect(status().isNoContent());

                verify(cancelProposalUseCase, times(1)).execute(proposalId);
        }

        @Test
        @DisplayName("Should list proposals successfully")
        void shouldListProposalsSuccessfully() throws Exception {
                // Given
                Pagination<ListProposalsUseCaseOutput> pagination = new Pagination<>(
                                0, 10, 1, 1L, java.util.List.of(
                                                new ListProposalsUseCaseOutput(1L, "John Doe",
                                                                new BigDecimal("10000.00"),
                                                                12, "IN_PROGRESS", Instant.now(), Instant.now())));

                when(listProposalsUseCase.execute(any(Page.class))).thenReturn(pagination);

                // When & Then
                mockMvc.perform(get("/proposals")
                                .param("page", "0")
                                .param("size", "10"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.items").isArray())
                                .andExpect(jsonPath("$.items").isNotEmpty())
                                .andExpect(jsonPath("$.currentPage").value(0))
                                .andExpect(jsonPath("$.perPage").value(10))
                                .andExpect(jsonPath("$.totalPages").value(1))
                                .andExpect(jsonPath("$.totalItems").value(1));

                verify(listProposalsUseCase, times(1)).execute(any(Page.class));
        }
}