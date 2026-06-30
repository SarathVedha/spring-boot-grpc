package com.vedha.mapper;

import com.google.protobuf.ByteString;
import com.vedha.dto.FundTransferRequestDto;
import com.vedha.dto.MoneyAmountDto;
import com.vedha.grpc.banking.AccountType;
import com.vedha.grpc.banking.FundTransferRequest;
import com.vedha.grpc.banking.MoneyAmount;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Component
public class TransactionManualMapper {

    public FundTransferRequest toProtoRequest(FundTransferRequestDto dto) {

        if (dto == null) {
            return null;
        }

        // 1. Initialize the Protobuf Builder
        FundTransferRequest.Builder builder = FundTransferRequest.newBuilder();

        // 2. Map standard primitive fields
        builder.setTransactionReference(dto.getTransactionReference());
        builder.setSenderAccountId(dto.getSenderAccountId());
        builder.setReceiverAccountId(dto.getReceiverAccountId());
        builder.setBranchRoutingCode(dto.getBranchRoutingCode());
        builder.setIsCrossBorder(dto.isCrossBorder());

        // 3. Map the digital signature (Base64 String -> ByteString)
        if (dto.getDigitalSignatureBase64() != null) {
            byte[] decoded = Base64.getDecoder().decode(dto.getDigitalSignatureBase64());
            builder.setDigitalSignature(ByteString.copyFrom(decoded));
        }

        // 4. Map the Account Type Enum
        builder.setSourceAccountType(mapAccountType(dto.getSourceAccountType()));

        // 5. Map the nested MoneyAmount object
        if (dto.getAmount() != null) {
            builder.setAmount(toProtoMoney(dto.getAmount()));
        }

        // 6. Map the collection List safely
        if (dto.getRiskAssessmentFlags() != null) {
            builder.addAllRiskAssessmentFlags(dto.getRiskAssessmentFlags());
        }

        // 7. SAFE MAP COPY: Convert potentially unmodifiable Jackson map to a fresh mutable HashMap
        if (dto.getAuditMetadata() != null) {
            Map<String, String> mutableMap = new HashMap<>(dto.getAuditMetadata());
            builder.putAllAuditMetadata(mutableMap);
        }

        return builder.build();
    }

    public MoneyAmount toProtoMoney(MoneyAmountDto dto) {
        if (dto == null) {
            return null;
        }

        return MoneyAmount.newBuilder()
                .setAmount(dto.getAmount())
                .setCurrency(dto.getCurrency() != null ? dto.getCurrency() : "")
                .build();
    }

    private AccountType mapAccountType(String sourceAccountType) {
        if (sourceAccountType == null) {
            return AccountType.UNKNOWN_ACCOUNT;
        }
        try {
            return AccountType.valueOf(sourceAccountType.toUpperCase());
        } catch (IllegalArgumentException e) {
            return AccountType.UNKNOWN_ACCOUNT;
        }
    }
}