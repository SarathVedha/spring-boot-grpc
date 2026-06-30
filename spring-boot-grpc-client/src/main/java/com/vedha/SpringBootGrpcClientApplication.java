package com.vedha;

import com.vedha.client.BankingClient;
import com.vedha.client.HelloClient;
import com.vedha.client.LedgerClientRunner;
import com.vedha.dto.FundTransferRequestDto;
import com.vedha.dto.MoneyAmountDto;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class SpringBootGrpcClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootGrpcClientApplication.class, args);
    }

    @Bean
    CommandLineRunner runner(HelloClient helloClient, BankingClient bankingClient, LedgerClientRunner ledgerClientRunner) {

        return args -> {

            helloClient.callHello("sarath");

            // 1. Create and populate the nested MoneyAmountDto object
            MoneyAmountDto amountDto = new MoneyAmountDto();
            amountDto.setAmount(25000.75);
            amountDto.setCurrency("INR");

            // 2. Create and populate the list of risk assessment flags
            List<String> riskFlags = new ArrayList<>();
            riskFlags.add("HIGH_VALUE");
            riskFlags.add("NEW_BENEFICIARY");

            // 3. Create a mutable HashMap for the audit metadata
            Map<String, String> auditMap = new HashMap<>();
            auditMap.put("DeviceIP", "103.45.201.12");
            auditMap.put("ClientOS", "Android-14");

            // 4. Create the main Master DTO and bind everything together
            FundTransferRequestDto requestDto = new FundTransferRequestDto();
            requestDto.setTransactionReference("8f3b9c78-62d1-4ba2-bd1a-96e0821c97a5");
            requestDto.setDigitalSignatureBase64("YmFua2luZy1zZWN1cml0eS10b2tlbi1oYXNo");
            requestDto.setSenderAccountId(9876543210L);    // Note the 'L' suffix for long literals
            requestDto.setReceiverAccountId(1234567890L);  // Note the 'L' suffix for long literals
            requestDto.setBranchRoutingCode(4001);
            requestDto.setCrossBorder(false);
            requestDto.setSourceAccountType("SAVINGS");
            requestDto.setAmount(amountDto);
            requestDto.setRiskAssessmentFlags(riskFlags);
            requestDto.setAuditMetadata(auditMap);

            bankingClient.executeSampleTransfer(requestDto);

            // UNARY single request and response
            ledgerClientRunner.runPaymentCheck();

            // SERVER STREAMING
            ledgerClientRunner.runStatementExport();

            // CLIENT STREAMING
            ledgerClientRunner.runBulkDepositUpload();

            // Bi-Directional STREAMING
            ledgerClientRunner.runLiveFraudMonitor();
        };
    }
}
