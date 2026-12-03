package com.gdufe.metacoin.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class TokenOverviewResponse {
    private String tokenName;
    private String tokenSymbol;
    private int decimals;
    private String contractAddress;
    private String rpcUrl;
    private boolean nodeConnected;
    private Long chainId;
    private Long latestBlockNumber;
    private BigDecimal gasPriceGwei;
    private BigDecimal totalSupply;
    private long recordedTxCount;
    private long trackedAccountCount;
}
