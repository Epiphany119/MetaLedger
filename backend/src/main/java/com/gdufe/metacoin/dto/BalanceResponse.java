package com.gdufe.metacoin.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BalanceResponse {
    private String address;
    private String contractAddress;
    private BigDecimal tokenBalance;
    private String tokenBalanceWei;
    private BigDecimal ethBalance;
    private boolean fromChain;
}
