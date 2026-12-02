package com.example.reconciliation;

import java.util.List;
import java.util.Map;
import java.net.URI;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ApiController {
    private final DemoBatches batches;
    private final ReconciliationRuns runs;

    ApiController(DemoBatches batches, ReconciliationRuns runs) {
        this.batches = batches;
        this.runs = runs;
    }

    @GetMapping("/api/batches")
    List<DemoBatches.BatchSummary> listBatches(
            @RequestAttribute(WorkshopAuthenticationFilter.MERCHANT_ATTRIBUTE) String merchant) {
        return batches.forMerchant(merchant);
    }

    @PostMapping("/api/reconciliation-runs")
    ResponseEntity<?> createRun(
            @RequestAttribute(WorkshopAuthenticationFilter.MERCHANT_ATTRIBUTE) String merchant,
            @RequestBody JsonNode request) {
        JsonNode batchId = request.get("batchId");
        if (batchId == null || !batchId.isTextual() || batchId.textValue().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "batchId must be a non-blank string"));
        }
        return batches.findForMerchant(merchant, batchId.textValue())
                .<ResponseEntity<?>>map(batch -> {
                    ReconciliationRuns.Run run = runs.create(merchant, batch);
                    return ResponseEntity.created(URI.create("/api/reconciliation-runs/" + run.id())).body(run);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Batch not found")));
    }

    @GetMapping("/api/reconciliation-runs/{id}")
    ResponseEntity<?> getRun(
            @RequestAttribute(WorkshopAuthenticationFilter.MERCHANT_ATTRIBUTE) String merchant,
            @PathVariable String id) {
        return runs.findForMerchant(merchant, id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Run not found")));
    }
}
