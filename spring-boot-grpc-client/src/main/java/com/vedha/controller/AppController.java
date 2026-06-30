package com.vedha.controller;

import com.vedha.client.BankingClient;
import com.vedha.client.HelloClient;
import com.vedha.dto.FundTransferRequestDto;
import com.vedha.dto.FundTransferResponseDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AppController {

    private final HelloClient helloClient;

    private final BankingClient bankingClient;

    public AppController(HelloClient helloClient, BankingClient bankingClient) {
        this.helloClient = helloClient;
        this.bankingClient = bankingClient;
    }

    @GetMapping("/hello")
    public String hello(@RequestParam String name) {

        return helloClient.callHello(name);
    }

    /**
     * {
     * "transactionReference": "8f3b9c78-62d1-4ba2-bd1a-96e0821c97a5",
     * "digitalSignatureBase64": "YmFua2luZy1zZWN1cml0eS10b2tlbi1oYXNo",
     * "senderAccountId": 9876543210,
     * "receiverAccountId": 1234567890,
     * "branchRoutingCode": 4001,
     * "isCrossBorder": false,
     * "sourceAccountType": "SAVINGS",
     * "amount": {
     * "amount": 25000.75,
     * "currency": "INR"
     * },
     * "riskAssessmentFlags": [
     * "HIGH_VALUE",
     * "NEW_BENEFICIARY"
     * ],
     * "auditMetadata": {
     * "DeviceIP": "103.45.201.12",
     * "ClientOS": "Android-14"
     * }
     * }
     */
    @PostMapping("/payment")
    public FundTransferResponseDto payment(@RequestBody FundTransferRequestDto transferRequestDto) {

        return bankingClient.executeSampleTransfer(transferRequestDto);
    }
}
