package com.example.reconciliation;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ApiControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listsOnlyTheAuthenticatedMerchantsBatches() throws Exception {
        mvc.perform(get("/api/batches").header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value("batch-a"))
                .andExpect(jsonPath("$[0].merchantRecordCount").value(4))
                .andExpect(jsonPath("$[0].providerRecordCount").value(4))
                .andExpect(jsonPath("$[1].id").value("batch-duplicates"));
        mvc.perform(get("/api/batches").header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-b"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value("batch-b"))
                .andExpect(jsonPath("$[0].merchantRecordCount").value(1))
                .andExpect(jsonPath("$[0].providerRecordCount").value(1));
    }

    @Test
    void rejectsMissingAndInvalidTokens() throws Exception {
        mvc.perform(get("/api/batches"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"error\":\"Unauthorized\"}", true));
        mvc.perform(get("/api/batches").header(HttpHeaders.AUTHORIZATION, "Bearer invalid"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(content().json("{\"error\":\"Unauthorized\"}", true));
        mvc.perform(post("/api/reconciliation-runs"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().json("{\"error\":\"Unauthorized\"}", true));
        mvc.perform(get("/api/reconciliation-runs/example"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().json("{\"error\":\"Unauthorized\"}", true));
    }

    @Test
    void createsAndRetrievesMerchantOwnedRun() throws Exception {
        MvcResult created = mvc.perform(post("/api/reconciliation-runs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"batchId\":\"batch-a\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.batchId").value("batch-a"))
                .andExpect(jsonPath("$.summary.total").value(5))
                .andExpect(jsonPath("$.summary.matched").value(1))
                .andExpect(jsonPath("$.summary.amountMismatch").value(1))
                .andExpect(jsonPath("$.summary.currencyMismatch").value(1))
                .andExpect(jsonPath("$.summary.missingProvider").value(1))
                .andExpect(jsonPath("$.summary.missingMerchant").value(1))
                .andExpect(jsonPath("$.results", hasSize(5)))
                .andExpect(jsonPath("$.results[0].paymentReference").value("PAY-101"))
                .andExpect(jsonPath("$.results[0].status").value("MATCHED"))
                .andExpect(jsonPath("$.results[0].merchantRecord.amountMinor").value(10000))
                .andExpect(jsonPath("$.results[0].providerRecord.amountMinor").value(10000))
                .andExpect(jsonPath("$.results[1].paymentReference").value("PAY-102"))
                .andExpect(jsonPath("$.results[1].status").value("AMOUNT_MISMATCH"))
                .andExpect(jsonPath("$.results[1].merchantRecord.amountMinor").value(7500))
                .andExpect(jsonPath("$.results[1].providerRecord.amountMinor").value(7000))
                .andExpect(jsonPath("$.results[2].paymentReference").value("PAY-103"))
                .andExpect(jsonPath("$.results[2].status").value("MISSING_PROVIDER"))
                .andExpect(jsonPath("$.results[2].providerRecord").doesNotExist())
                .andExpect(jsonPath("$.results[3].paymentReference").value("PAY-105"))
                .andExpect(jsonPath("$.results[3].status").value("CURRENCY_MISMATCH"))
                .andExpect(jsonPath("$.results[3].merchantRecord.currency").value("USD"))
                .andExpect(jsonPath("$.results[3].providerRecord.currency").value("EUR"))
                .andExpect(jsonPath("$.results[4].paymentReference").value("PAY-104"))
                .andExpect(jsonPath("$.results[4].status").value("MISSING_MERCHANT"))
                .andExpect(jsonPath("$.results[4].merchantRecord").doesNotExist())
                .andReturn();
        JsonNode run = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = run.get("id").asText();
        String location = "/api/reconciliation-runs/" + id;
        assertEquals(location, created.getResponse().getHeader(HttpHeaders.LOCATION));
        assertTrue(run.get("results").get(2).get("providerRecord").isNull());
        assertTrue(run.get("results").get(4).get("merchantRecord").isNull());
        String retrieved = mvc.perform(get(location)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertEquals(run, objectMapper.readTree(retrieved));
        mvc.perform(get(location)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-b"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"error\":\"Run not found\"}", true));

        String second = mvc.perform(post("/api/reconciliation-runs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"batchId\":\"batch-a\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        assertNotEquals(id, objectMapper.readTree(second).get("id").asText());
    }

    @Test
    void validatesRequestsAndHidesOtherMerchantsBatchesAndUnknownRuns() throws Exception {
        for (String body : new String[] {"{}", "{\"batchId\":null}", "{\"batchId\":\" \"}",
                "{\"batchId\":\"\\t\\n\"}", "{\"batchId\":123}", "{\"batchId\":true}", "[]", "null"}) {
            mvc.perform(post("/api/reconciliation-runs")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a")
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(content().json("{\"error\":\"batchId must be a non-blank string\"}", true));
        }
        for (String body : new String[] {"", "{\"batchId\":"}) {
            mvc.perform(post("/api/reconciliation-runs")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a")
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(content().json("{\"error\":\"Invalid JSON request\"}", true));
        }
        for (String batchId : new String[] {"batch-b", "missing"}) {
            mvc.perform(post("/api/reconciliation-runs")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"batchId\":\"" + batchId + "\"}"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(content().json("{\"error\":\"Batch not found\"}", true));
        }
        mvc.perform(get("/api/reconciliation-runs/unknown")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a"))
                .andExpect(status().isNotFound())
                .andExpect(content().json("{\"error\":\"Run not found\"}", true));
        mvc.perform(post("/api/reconciliation-runs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-b")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"batchId\":\"batch-b\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.summary.matched").value(1));
    }

    @Test
    void rejectsDuplicateReferenceBatchWithoutExposingItToOtherMerchants() throws Exception {
        String body = "{\"batchId\":\"batch-duplicates\"}";
        mvc.perform(post("/api/reconciliation-runs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"error\":\"Duplicate payment references in batch\"}", true));
        mvc.perform(post("/api/reconciliation-runs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-b")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound())
                .andExpect(content().json("{\"error\":\"Batch not found\"}", true));
    }

    @Test
    void frameworkErrorsUseTheSameJsonShape() throws Exception {
        mvc.perform(put("/api/batches")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"error\":\"Method Not Allowed\"}", true));
        mvc.perform(post("/api/reconciliation-runs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a")
                        .contentType(MediaType.TEXT_PLAIN).content("not json"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"error\":\"Unsupported Media Type\"}", true));
        mvc.perform(get("/api/no-such-endpoint")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer workshop-token-a"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"error\":\"Not Found\"}", true));
    }
}
