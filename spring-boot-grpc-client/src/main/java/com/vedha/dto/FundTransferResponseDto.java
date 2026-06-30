package com.vedha.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FundTransferResponseDto {

    private String coreBankingStatus;

    private long settlementTimestamp;

}