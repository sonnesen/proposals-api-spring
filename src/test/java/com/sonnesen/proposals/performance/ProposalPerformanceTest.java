package com.sonnesen.proposals.performance;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sonnesen.proposals.TestcontainersConfiguration;
import com.sonnesen.proposals.infrastructure.proposal.model.CreateProposalRequest;
import com.sonnesen.proposals.infrastructure.proposal.persistence.ProposalRepository;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(classes = com.sonnesen.proposals.infrastructure.Main.class, webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@DisplayName("Proposals API Performance Tests")
class ProposalPerformanceTest {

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
    @DisplayName("Should handle batch creation of proposals")
    void shouldHandleBatchCreationOfProposals() throws Exception {
        int batchSize = 100;
        long startTime = System.currentTimeMillis();

        // Create proposals sequentially
        for (int i = 0; i < batchSize; i++) {
            CreateProposalRequest request = new CreateProposalRequest(
                    "Customer " + i,
                    new BigDecimal(String.valueOf(1000 + i)),
                    12 + (i % 48) // Vary term between 12-59 months
            );

            mockMvc.perform(post("/proposals")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Verify all proposals were created
        mockMvc.perform(get("/proposals")
                .param("page", "0")
                .param("per_page", String.valueOf(batchSize)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(batchSize));

        // Performance assertion - should complete within reasonable time
        assertTrue(duration < 30000, "Batch creation took too long: " + duration + "ms");
        System.out.println("Batch creation of " + batchSize + " proposals took: " + duration + "ms");
    }

    @Test
    @DisplayName("Should handle concurrent proposal creation")
    void shouldHandleConcurrentProposalCreation() throws Exception {
        int numberOfThreads = 10;
        int proposalsPerThread = 5;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);

        long startTime = System.currentTimeMillis();

        // Create concurrent tasks
        CompletableFuture<?>[] futures = IntStream.range(0, numberOfThreads)
                .mapToObj(threadId -> CompletableFuture.runAsync(() -> {
                    try {
                        for (int i = 0; i < proposalsPerThread; i++) {
                            CreateProposalRequest request = new CreateProposalRequest(
                                    "Customer " + threadId + "-" + i,
                                    new BigDecimal(String.valueOf(1000 + threadId * 100 + i)),
                                    12 + (i % 48));

                            mockMvc.perform(post("/proposals")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                                    .andExpect(status().isCreated());
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }, executor))
                .toArray(CompletableFuture[]::new);

        // Wait for all tasks to complete
        CompletableFuture.allOf(futures).join();
        executor.shutdown();

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Verify all proposals were created
        int expectedTotal = numberOfThreads * proposalsPerThread;
        mockMvc.perform(get("/proposals")
                .param("page", "0")
                .param("per_page", String.valueOf(expectedTotal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(expectedTotal));

        // Performance assertion
        assertTrue(duration < 20000, "Concurrent creation took too long: " + duration + "ms");
        System.out.println("Concurrent creation of " + expectedTotal + " proposals took: " + duration + "ms");
    }

    @Test
    @DisplayName("Should handle large pagination efficiently")
    void shouldHandleLargePaginationEfficiently() throws Exception {
        int totalProposals = 500;

        // Create many proposals
        for (int i = 0; i < totalProposals; i++) {
            CreateProposalRequest request = new CreateProposalRequest(
                    "Customer " + i,
                    new BigDecimal(String.valueOf(1000 + i)),
                    12 + (i % 48));

            mockMvc.perform(post("/proposals")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // Test pagination performance
        long startTime = System.currentTimeMillis();

        // Test various page sizes
        int[] pageSizes = { 10, 25, 50, 100 };
        for (int pageSize : pageSizes) {
            int totalPages = (totalProposals + pageSize - 1) / pageSize;

            // Test first, middle, and last pages
            int[] pagesToTest = { 0, totalPages / 2, totalPages - 1 };

            for (int page : pagesToTest) {
                mockMvc.perform(get("/proposals")
                        .param("page", String.valueOf(page))
                        .param("per_page", String.valueOf(pageSize)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.currentPage").value(page))
                        .andExpect(jsonPath("$.perPage").value(pageSize));
            }
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Performance assertion
        assertTrue(duration < 10000, "Pagination took too long: " + duration + "ms");
        System.out.println("Pagination tests took: " + duration + "ms");
    }

    @Test
    @DisplayName("Should handle rapid status changes efficiently")
    void shouldHandleRapidStatusChangesEfficiently() throws Exception {
        int numberOfProposals = 50;

        // Create proposals
        Long[] proposalIds = new Long[numberOfProposals];
        for (int i = 0; i < numberOfProposals; i++) {
            CreateProposalRequest request = new CreateProposalRequest(
                    "Customer " + i,
                    new BigDecimal(String.valueOf(1000 + i)),
                    12);

            mockMvc.perform(post("/proposals")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());

            // Assuming sequential IDs starting from 1
            proposalIds[i] = (long) (i + 1);
        }

        long startTime = System.currentTimeMillis();

        // Perform rapid status changes
        for (int i = 0; i < numberOfProposals; i++) {
            Long proposalId = proposalIds[i];

            if (i % 3 == 0) {
                // Approve
                mockMvc.perform(patch("/proposals/{id}/approve", proposalId))
                        .andExpect(status().isNoContent());
            } else if (i % 3 == 1) {
                // Reject
                mockMvc.perform(patch("/proposals/{id}/reject", proposalId))
                        .andExpect(status().isNoContent());
            } else {
                // Cancel
                mockMvc.perform(patch("/proposals/{id}/cancel", proposalId))
                        .andExpect(status().isNoContent());
            }
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Performance assertion
        assertTrue(duration < 15000, "Status changes took too long: " + duration + "ms");
        System.out.println("Rapid status changes for " + numberOfProposals + " proposals took: " + duration + "ms");
    }
}