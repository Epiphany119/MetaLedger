package com.gdufe.metacoin.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRecordRequest {

    @NotBlank(message = "交易哈希不能为空")
    @Pattern(regexp = "^0x[a-fA-F0-9]{64}$", message = "交易哈希格式不正确")
    private String txHash;

    @NotBlank(message = "发送方地址不能为空")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "发送方地址格式不正确")
    private String fromAddress;

    @NotBlank(message = "接收方地址不能为空")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "接收方地址格式不正确")
    private String toAddress;

    @NotNull(message = "转账金额不能为空")
    @DecimalMin(value = "0.000000000000000001", message = "转账金额必须大于 0")
    private BigDecimal amount;

    private Long gasUsed;
    private BigDecimal gasPriceGwei;
    private Long blockNumber;
    private String status;
    private String txType;
    private String remark;
}
