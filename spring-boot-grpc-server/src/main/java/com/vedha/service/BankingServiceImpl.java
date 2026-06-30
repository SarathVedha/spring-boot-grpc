package com.vedha.service;

import com.vedha.grpc.banking.FinancialTransactionServiceGrpc;
import com.vedha.grpc.banking.FundTransferRequest;
import com.vedha.grpc.banking.FundTransferResponse;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class BankingServiceImpl extends FinancialTransactionServiceGrpc.FinancialTransactionServiceImplBase {

    @Override
    public void processTransfer(FundTransferRequest request, StreamObserver<FundTransferResponse> responseObserver) {

        System.out.println("request = " + request);

        FundTransferResponse response = FundTransferResponse.newBuilder().setCoreBankingStatus("SETTLED")
                .setSettlementTimestamp(System.currentTimeMillis()).build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
