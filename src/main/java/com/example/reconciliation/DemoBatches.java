package com.example.reconciliation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

@Component
class DemoBatches {
    private final Map<String, List<Batch>> byMerchant = Map.of(
            "merchant-a", List.of(new Batch("batch-a",
                    List.of(new PaymentRecord("PAY-101", "USD", 10000),
                            new PaymentRecord("PAY-102", "USD", 7500),
                            new PaymentRecord("PAY-103", "USD", 5000),
                            new PaymentRecord("PAY-105", "USD", 4000)),
                    List.of(new PaymentRecord("PAY-101", "USD", 10000),
                            new PaymentRecord("PAY-102", "USD", 7000),
                            new PaymentRecord("PAY-104", "USD", 2500),
                            new PaymentRecord("PAY-105", "EUR", 4000))),
                    new Batch("batch-duplicates",
                            List.of(new PaymentRecord("PAY-DUP-M", "USD", 1000),
                                    new PaymentRecord("PAY-DUP-M", "USD", 2000)),
                            List.of(new PaymentRecord("PAY-DUP-P", "USD", 1000),
                                    new PaymentRecord("PAY-DUP-P", "USD", 2000)))),
            "merchant-b", List.of(new Batch("batch-b",
                    List.of(new PaymentRecord("pay-b-1", "GBP", 1500)),
                    List.of(new PaymentRecord("pay-b-1", "GBP", 1500)))));

    List<BatchSummary> forMerchant(String merchant) {
        return byMerchant.getOrDefault(merchant, List.of()).stream()
                .map(batch -> new BatchSummary(batch.id(), batch.merchantRecords().size(),
                        batch.providerRecords().size()))
                .toList();
    }

    Optional<Batch> findForMerchant(String merchant, String batchId) {
        return byMerchant.getOrDefault(merchant, List.of()).stream()
                .filter(batch -> batch.id().equals(batchId))
                .findFirst();
    }

    record PaymentRecord(String paymentReference, String currency, long amountMinor) {
        PaymentRecord {
            if (paymentReference == null || paymentReference.isBlank() || currency == null || currency.isBlank()) {
                throw new IllegalArgumentException("Payment reference and currency are required");
            }
        }
    }

    record Batch(String id, List<PaymentRecord> merchantRecords, List<PaymentRecord> providerRecords) {
        Batch {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Batch id is required");
            }
            merchantRecords = List.copyOf(merchantRecords);
            providerRecords = List.copyOf(providerRecords);
        }
    }

    record BatchSummary(String id, int merchantRecordCount, int providerRecordCount) {}
}
