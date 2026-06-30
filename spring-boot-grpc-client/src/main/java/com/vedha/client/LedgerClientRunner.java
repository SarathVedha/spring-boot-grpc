package com.vedha.client;

import com.vedha.grpc.banking.ledger.*;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.stereotype.Component;

import java.util.Iterator;

@Component
@ImportGrpcClients(target = "ledger-service-provider", types = {LedgerServiceGrpc.LedgerServiceBlockingStub.class, LedgerServiceGrpc.LedgerServiceStub.class})
public class LedgerClientRunner {

    private final LedgerServiceGrpc.LedgerServiceBlockingStub blockingStub;

    private final LedgerServiceGrpc.LedgerServiceStub asyncStub;

    public LedgerClientRunner(LedgerServiceGrpc.LedgerServiceBlockingStub blockingStub, LedgerServiceGrpc.LedgerServiceStub asyncStub) {
        this.blockingStub = blockingStub;
        this.asyncStub = asyncStub;
    }

    // 1. UNARY TEST
    public void runPaymentCheck() {
        PaymentRequest request = PaymentRequest.newBuilder()
                .setAccountId("ACC-7788")
                .setAmount(450.00)
                .setMerchant("Electronics Store")
                .build();

        PaymentResponse response = blockingStub.processPayment(request);
        System.out.println("[Payment Result] Status: " + response.getStatus() + " | Ref ID: " + response.getTxId());
    }

    // 2. SERVER STREAMING TEST
    public void runStatementExport() {
        StatementRequest request = StatementRequest.newBuilder()
                .setAccountId("ACC-7788")
                .setMonthYear("06-2026")
                .build();

        Iterator<StatementLine> lines = blockingStub.exportStatement(request);
        while (lines.hasNext()) {
            StatementLine row = lines.next();
            System.out.println("[Statement Line] Date: " + row.getDate() + " | " + row.getDescription() + " | " + row.getType() + " : $" + row.getAmount());
        }
    }

    // 3. CLIENT STREAMING TEST
    public void runBulkDepositUpload() {

        StreamObserver<BulkDepositSummary> summaryResponseObserver = new StreamObserver<>() {
            @Override
            public void onNext(BulkDepositSummary summary) {
                System.out.println("[Batch Confirmation] Batch: " + summary.getBatchId() + " Total Checks: " + summary.getChecksProcessed() + " Total Sum: $" + summary.getTotalValue() + " Status: " + summary.getClearanceStatus());
            }

            @Override
            public void onError(Throwable t) {
            }

            @Override
            public void onCompleted() {
            }
        };

        StreamObserver<CheckDepositRequest> uploadPipe = asyncStub.bulkCheckDeposit(summaryResponseObserver);

        String batchId = "BATCH-0099X";
        uploadPipe.onNext(CheckDepositRequest.newBuilder().setBatchId(batchId).setCheckNumber("CHK-101").setAmount(500.00).build());
        uploadPipe.onNext(CheckDepositRequest.newBuilder().setBatchId(batchId).setCheckNumber("CHK-102").setAmount(1250.50).build());
        uploadPipe.onNext(CheckDepositRequest.newBuilder().setBatchId(batchId).setCheckNumber("CHK-103").setAmount(80.00).build());

        uploadPipe.onCompleted(); // Done uploading the batch of checks
    }

    // 4. BI-DIRECTIONAL STREAMING TEST
    public void runLiveFraudMonitor() throws InterruptedException {
        StreamObserver<RiskAssessmentResult> realTimeVerdictObserver = new StreamObserver<>() {
            @Override
            public void onNext(RiskAssessmentResult decision) {
                System.out.println("[Live Risk Verdict] TX: " + decision.getTxId() + " | Threat level: " + decision.getRiskLevel() + " | Strategy Action: " + decision.getAction());
            }

            @Override
            public void onError(Throwable t) {
            }

            @Override
            public void onCompleted() {
                System.out.println("Security pipeline closed.");
            }
        };

        StreamObserver<RiskCheckPayload> securityPipe = asyncStub.monitorLiveTransactions(realTimeVerdictObserver);

        // Simulate streaming actions in parallel
        System.out.println("Streaming Event 1...");
        securityPipe.onNext(RiskCheckPayload.newBuilder().setTxId("TX-901").setAmount(45.00).setSourceIp("12.45.201.2").build());
        Thread.sleep(200);

        System.out.println("Streaming Event 2 (Triggering Fraud Threat Level)...");
        securityPipe.onNext(RiskCheckPayload.newBuilder().setTxId("TX-902").setAmount(54000.00).setSourceIp("192.168.99.4").build());
        Thread.sleep(200);

        securityPipe.onCompleted(); // Complete the pipeline
    }
}