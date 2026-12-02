package com.example.reconciliation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Service;

@Service
class ReconciliationRuns {
    private final ConcurrentMap<String, OwnedRun> runs = new ConcurrentHashMap<>();

    Run create(String merchant, DemoBatches.Batch batch) {
        List<Result> results = reconcile(batch);
        Summary summary = new Summary(results.size(),
                count(results, Status.MATCHED), count(results, Status.AMOUNT_MISMATCH),
                count(results, Status.CURRENCY_MISMATCH), count(results, Status.MISSING_PROVIDER),
                count(results, Status.MISSING_MERCHANT));
        Run run;
        OwnedRun ownedRun;
        do {
            run = new Run("run-" + UUID.randomUUID(), batch.id(), summary, results);
            ownedRun = new OwnedRun(merchant, run);
        } while (runs.putIfAbsent(run.id(), ownedRun) != null);
        return run;
    }

    Optional<Run> findForMerchant(String merchant, String id) {
        OwnedRun owned = runs.get(id);
        return owned != null && owned.merchant().equals(merchant)
                ? Optional.of(owned.run()) : Optional.empty();
    }

    static List<Result> reconcile(DemoBatches.Batch batch) {
        validateUniqueReferences(batch.merchantRecords());
        validateUniqueReferences(batch.providerRecords());
        Map<String, DemoBatches.PaymentRecord> remainingProviders = new LinkedHashMap<>();
        for (DemoBatches.PaymentRecord provider : batch.providerRecords()) {
            remainingProviders.put(provider.paymentReference(), provider);
        }
        List<Result> results = new ArrayList<>();
        for (DemoBatches.PaymentRecord merchant : batch.merchantRecords()) {
            DemoBatches.PaymentRecord provider = remainingProviders.remove(merchant.paymentReference());
            Status status;
            if (provider == null) {
                status = Status.MISSING_PROVIDER;
            } else if (!merchant.currency().equals(provider.currency())) {
                status = Status.CURRENCY_MISMATCH;
            } else if (merchant.amountMinor() != provider.amountMinor()) {
                status = Status.AMOUNT_MISMATCH;
            } else {
                status = Status.MATCHED;
            }
            results.add(new Result(merchant.paymentReference(), status, merchant, provider));
        }
        for (DemoBatches.PaymentRecord provider : remainingProviders.values()) {
            results.add(new Result(provider.paymentReference(), Status.MISSING_MERCHANT, null, provider));
        }
        return List.copyOf(results);
    }

    private static void validateUniqueReferences(List<DemoBatches.PaymentRecord> records) {
        Set<String> references = new HashSet<>();
        for (DemoBatches.PaymentRecord record : records) {
            if (!references.add(record.paymentReference())) {
                throw new DuplicatePaymentReferenceException();
            }
        }
    }

    private static long count(List<Result> results, Status status) {
        return results.stream().filter(result -> result.status() == status).count();
    }

    enum Status { MATCHED, AMOUNT_MISMATCH, CURRENCY_MISMATCH, MISSING_PROVIDER, MISSING_MERCHANT }

    record Result(String paymentReference, Status status, DemoBatches.PaymentRecord merchantRecord,
            DemoBatches.PaymentRecord providerRecord) {}

    record Summary(int total, long matched, long amountMismatch, long currencyMismatch,
            long missingProvider, long missingMerchant) {}

    record Run(String id, String batchId, Summary summary, List<Result> results) {}

    static class DuplicatePaymentReferenceException extends IllegalArgumentException {
        DuplicatePaymentReferenceException() {
            super("Duplicate payment references in batch");
        }
    }

    private record OwnedRun(String merchant, Run run) {}
}
