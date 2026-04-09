package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class OrderCreateRequest {
    @NotNull(message = "套餐类型不能为空")
    private Integer planType;
    @NotNull(message = "支付方式不能为空")
    private Integer payType;
}
