package com.sonnesen.proposals.infrastructure.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sonnesen.proposals.application.proposal.shared.pagination.Pagination;
import com.sonnesen.proposals.infrastructure.proposal.model.CreateProposalRequest;
import com.sonnesen.proposals.infrastructure.proposal.model.ProposalResponse;
import com.sonnesen.proposals.infrastructure.proposal.model.UpdateProposalRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RequestMapping("/proposals")
@Tag(name = "Proposals", description = "API for managing proposals")
public interface ProposalApi {

        @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
        @Operation(summary = "Create a new proposal", description = "Creates a new proposal with the provided details.", operationId = "createProposal")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Proposal created successfully"),
                        @ApiResponse(responseCode = "400", description = "Invalid input data"),
                        @ApiResponse(responseCode = "500", description = "Internal server error") })
        ResponseEntity<?> createProposal(@RequestBody @Valid CreateProposalRequest request);

        @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
        @Operation(summary = "List proposals", description = "Retrieves a paginated list of proposals.", operationId = "listProposals")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Proposals retrieved successfully"),
                        @ApiResponse(responseCode = "500", description = "Internal server error") })
        Pagination<ProposalResponse> listProposals(
                        @RequestParam(name = "page", required = false, defaultValue = "0") int page,
                        @RequestParam(name = "per_page", required = false, defaultValue = "10") int perPage);

        @GetMapping(value = "/{proposalId}", produces = MediaType.APPLICATION_JSON_VALUE)
        @Operation(summary = "Get proposal by ID", description = "Retrieves the details of a proposal by its ID.", operationId = "getProposalById")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Proposal retrieved successfully"),
                        @ApiResponse(responseCode = "404", description = "Proposal not found"),
                        @ApiResponse(responseCode = "500", description = "Internal server error") })
        ResponseEntity<ProposalResponse> getProposalById(@PathVariable Long proposalId);

        @PutMapping(value = "/{proposalId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
        @Operation(summary = "Update proposal", description = "Updates the details of an existing proposal.", operationId = "updateProposal")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Proposal updated successfully"),
                        @ApiResponse(responseCode = "400", description = "Invalid input data"),
                        @ApiResponse(responseCode = "404", description = "Proposal not found"),
                        @ApiResponse(responseCode = "500", description = "Internal server error") })
        ResponseEntity<ProposalResponse> updateProposal(@PathVariable Long proposalId,
                        @RequestBody @Valid UpdateProposalRequest request);

        @PatchMapping("/{proposalId}/approve")
        @Operation(summary = "Approve proposal", description = "Approves an existing proposal.", operationId = "approveProposal")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Proposal approved successfully"),
                        @ApiResponse(responseCode = "404", description = "Proposal not found"),
                        @ApiResponse(responseCode = "500", description = "Internal server error") })
        ResponseEntity<Void> approveProposal(@PathVariable Long proposalId);

        @PatchMapping("/{proposalId}/reject")
        @Operation(summary = "Reject proposal", description = "Rejects an existing proposal.", operationId = "rejectProposal")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Proposal rejected successfully"),
                        @ApiResponse(responseCode = "404", description = "Proposal not found"),
                        @ApiResponse(responseCode = "500", description = "Internal server error") })
        ResponseEntity<Void> rejectProposal(@PathVariable Long proposalId);

        @PatchMapping("/{proposalId}/cancel")
        @Operation(summary = "Cancel proposal", description = "Cancels an existing proposal.", operationId = "cancelProposal")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Proposal canceled successfully"),
                        @ApiResponse(responseCode = "404", description = "Proposal not found"),
                        @ApiResponse(responseCode = "500", description = "Internal server error") })
        ResponseEntity<Void> cancelProposal(@PathVariable Long proposalId);
}
