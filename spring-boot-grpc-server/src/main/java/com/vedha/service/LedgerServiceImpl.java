package com.vedha.service;

import com.vedha.grpc.banking.ledger.*;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class LedgerServiceImpl extends LedgerServiceGrpc.LedgerServiceImplBase {

    // 1. UNARY: Standard Payment Process
    // grpcurl -plaintext localhost:9090 LedgerService/ProcessPayment
    @Override
    public void processPayment(PaymentRequest request, StreamObserver<PaymentResponse> responseObserver) {
        System.out.println("Processing standard debit request of $" + request.getAmount() + " at " + request.getMerchant());
        
        PaymentResponse response = PaymentResponse.newBuilder()
                .setTxId(UUID.randomUUID().toString())
                .setStatus("APPROVED")
                .setRemainingBalance(4850.25)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // 2. SERVER STREAMING: Download Account Statement chunks line-by-line
    @Override
    public void exportStatement(StatementRequest request, StreamObserver<StatementLine> responseObserver) {
        System.out.println("Exporting ledger data statements for Account: " + request.getAccountId());

        // Simulate reading transaction rows from a database and pushing them on the fly
        String[] dates = {"2026-06-01", "2026-06-12", "2026-06-25"};
        double[] amounts = {45.50, 1200.00, 8.50};
        String[] types = {"DEBIT", "CREDIT", "DEBIT"};
        String[] descriptions = {"Grocery Store", "Salary Pay", "Coffee Shop"};

        for (int i = 0; i < 3; i++) {
            StatementLine line = StatementLine.newBuilder()
                    .setDate(dates[i])
                    .setAmount(amounts[i])
                    .setType(types[i])
                    .setDescription(descriptions[i])
                    .build();

            responseObserver.onNext(line); // Stream individual database row records to client instantly
            try { Thread.sleep(300); } catch (InterruptedException ignored) {} // Simulating DB read delays
        }
        responseObserver.onCompleted();
    }

    // 3. CLIENT STREAMING: Process a bulk upload of check deposits
    @Override
    public StreamObserver<CheckDepositRequest> bulkCheckDeposit(StreamObserver<BulkDepositSummary> responseObserver) {
        return new StreamObserver<>() {
            private String currentBatchId = "";
            private int totalChecks = 0;
            private double totalValue = 0;

            @Override
            public void onNext(CheckDepositRequest check) {
                this.currentBatchId = check.getBatchId();
                this.totalChecks++;
                this.totalValue += check.getAmount();
                System.out.println("Queued Check #" + check.getCheckNumber() + " valued at $" + check.getAmount() + " to internal batch system.");
            }

            @Override

            public void onError(Throwable t) { System.err.println("Batch Stream Failed: " + t.getMessage()); }

            @Override
            public void onCompleted() {
                // When client completes the upload, process the settlement and respond once
                BulkDepositSummary summary = BulkDepositSummary.newBuilder()
                        .setBatchId(currentBatchId)
                        .setChecksProcessed(totalChecks)
                        .setTotalValue(totalValue)
                        .setClearanceStatus("PENDING_VERIFICATION")
                        .build();

                responseObserver.onNext(summary);
                responseObserver.onCompleted();
            }
        };
    }

    // 4. BI-DIRECTIONAL STREAMING: Evaluate incoming data for fraud patterns concurrently
    @Override
    public StreamObserver<RiskCheckPayload> monitorLiveTransactions(StreamObserver<RiskAssessmentResult> responseObserver) {
        return new StreamObserver<>() {
            @Override
            public void onNext(RiskCheckPayload riskPayload) {
                System.out.println("Evaluating fraud risk matrix for Transaction: " + riskPayload.getTxId());

                // Run business fraud checks concurrently inside the open stream pipeline
                String riskLevel = "LOW";
                String action = "ALLOW";
                
                if (riskPayload.getAmount() > 10000.00 || riskPayload.getSourceIp().startsWith("192.168.99")) {
                    riskLevel = "CRITICAL";
                    action = "BLOCK_AND_HOLD_FUNDS";
                }

                RiskAssessmentResult decision = RiskAssessmentResult.newBuilder()
                        .setTxId(riskPayload.getTxId())
                        .setRiskLevel(riskLevel)
                        .setAction(action)
                        .build();

                responseObserver.onNext(decision); // Push the instant risk verdict back down the line
            }

            @Override
            public void onError(Throwable t) { System.err.println("Fraud pipe closed ungracefully."); }

            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
            }
        };
    }
}