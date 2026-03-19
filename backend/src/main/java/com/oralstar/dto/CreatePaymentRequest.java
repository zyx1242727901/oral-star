package com.oralstar.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 创建支付订单请求DTO
 */
@Data
public class CreatePaymentRequest {

    /**
     * 商品类型，固定为 vip_permanent
     */
    @NotBlank(message = "商品类型不能为空")
    private String productType;
}
