package com.vedha.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class FundTransferRequestDto {

    private String transactionReference;

    private String digitalSignatureBase64;

    private long senderAccountId;

    private long receiverAccountId;

    private int branchRoutingCode;

    private boolean isCrossBorder;

    private String sourceAccountType;

    private MoneyAmountDto amount;

    private List<String> riskAssessmentFlags;

    private Map<String, String> auditMetadata;

}