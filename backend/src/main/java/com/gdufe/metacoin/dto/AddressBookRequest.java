package com.gdufe.metacoin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddressBookRequest {

    private String ownerAddress;

    @NotBlank(message = "地址别名不能为空")
    @Size(max = 64, message = "别名长度不能超过 64 个字符")
    private String label;

    @NotBlank(message = "钱包地址不能为空")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "钱包地址格式不正确")
    private String walletAddress;

    @Size(max = 255, message = "备注长度不能超过 255 个字符")
    private String note;
}
