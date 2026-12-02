package com.example.reconciliation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class ReconciliationRunsTest {
    @Test
    void matchesExactReferencesAndChecksCurrencyBeforeAmount() {
        var batch = new DemoBatches.Batch("test",
                List.of(new DemoBatches.PaymentRecord("ref", "USD", 10),
                        new DemoBatches.PaymentRecord("different", "USD", 10)),
                List.of(new DemoBatches.PaymentRecord("REF", "USD", 10),
                        new DemoBatches.PaymentRecord("different", "EUR", 20)));

        var results = ReconciliationRuns.reconcile(batch);

        assertEquals(List.of("ref", "different", "REF"),
                results.stream().map(ReconciliationRuns.Result::paymentReference).toList());
        assertEquals(List.of(ReconciliationRuns.Status.MISSING_PROVIDER,
                        ReconciliationRuns.Status.CURRENCY_MISMATCH, ReconciliationRuns.Status.MISSING_MERCHANT),
                results.stream().map(ReconciliationRuns.Result::status).toList());
        assertNull(results.get(0).providerRecord());
        assertNull(results.get(2).merchantRecord());
        assertEquals(batch.merchantRecords().get(1), results.get(1).merchantRecord());
        assertEquals(batch.providerRecords().get(1), results.get(1).providerRecord());
    }

    @Test
    void rejectsDuplicatesInEitherSourceBeforeCreatingARun() {
        var first = new DemoBatches.PaymentRecord("ref", "USD", 10);
        var duplicate = new DemoBatches.PaymentRecord("ref", "USD", 20);
        var unique = List.of(first);
        var duplicates = List.of(first, duplicate);
        var runs = new ReconciliationRuns();

        var duplicateMerchant = new DemoBatches.Batch("merchant-duplicate", duplicates, unique);
        var duplicateProvider = new DemoBatches.Batch("provider-duplicate", unique, duplicates);
        assertThrows(IllegalArgumentException.class, () -> runs.create("merchant-a", duplicateMerchant));
        assertThrows(IllegalArgumentException.class, () -> runs.create("merchant-a", duplicateProvider));
    }
}
