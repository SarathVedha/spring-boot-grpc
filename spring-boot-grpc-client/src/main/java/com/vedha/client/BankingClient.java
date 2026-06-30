package com.vedha.client;

import com.vedha.dto.FundTransferRequestDto;
import com.vedha.dto.FundTransferResponseDto;
import com.vedha.grpc.banking.FinancialTransactionServiceGrpc;
import com.vedha.grpc.banking.FundTransferRequest;
import com.vedha.grpc.banking.FundTransferResponse;
import com.vedha.mapper.TransactionManualMapper;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.stereotype.Component;

@Component
@ImportGrpcClients(target = "banking", types = FinancialTransactionServiceGrpc.FinancialTransactionServiceBlockingStub.class)
public class BankingClient {

    private final TransactionManualMapper mapper;

    private final FinancialTransactionServiceGrpc.FinancialTransactionServiceBlockingStub financialTransactionService;

    public BankingClient(TransactionManualMapper mapper, FinancialTransactionServiceGrpc.FinancialTransactionServiceBlockingStub financialTransactionService) {
        this.mapper = mapper;
        this.financialTransactionService = financialTransactionService;
    }

    public FundTransferResponseDto executeSampleTransfer(FundTransferRequestDto requestDto) {

//        // Build the MoneyAmount object using double
//        MoneyAmount money = MoneyAmount.newBuilder()
//                .setAmount(1500.50) // Passing double directly
//                .setCurrency("USD")
//                .build();
//
//        // Build the main request
//        FundTransferRequest request = FundTransferRequest.newBuilder()
//                .setTransactionReference("TXN-998877")
//                .setSenderAccountId(10002345L)
//                .setReceiverAccountId(20009876L)
//                .setBranchRoutingCode(121)
//                .setSourceAccountType(AccountType.SAVINGS)
//                .setAmount(money)
//                .setIsCrossBorder(false)
//                .addRiskAssessmentFlags("NEW_DEVICE")
//                .addRiskAssessmentFlags("HIGH_VALUE")
////                .addAllRiskAssessmentFlags(List.of("NEW_DEVICE", "HIGH_VALUE"))
//                .putAuditMetadata("DeviceIP", "192.168.1.5")
//                .putAuditMetadata("DeviceType", "MOBILE")
//                .putAuditMetadata("Location", "INDIA")
////                .putAllAuditMetadata(Map.of("DeviceIP", "192.168.1.5", "DeviceType", "MOBILE", "Location", "INDIA"))
//                .build();

        FundTransferRequest protoRequest = mapper.toProtoRequest(requestDto);

        // Execute gRPC call
        FundTransferResponse response = financialTransactionService.processTransfer(protoRequest);
        System.out.println("response = " + response);

        return new FundTransferResponseDto(
                response.getCoreBankingStatus(),
                response.getSettlementTimestamp()
        );
    }
}
