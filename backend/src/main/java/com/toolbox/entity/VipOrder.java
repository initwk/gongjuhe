package com.toolbox.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VipOrder {
    private Long id;
    private String orderNo;
    private Long userId;
    private Integer planType;
    private BigDecimal amount;
    private Integer payType;
    private Integer payStatus;
    private String transactionId;
    private LocalDateTime payTime;
    private LocalDateTime expireTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
