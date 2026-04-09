package com.toolbox.service;

import com.toolbox.entity.VipOrder;

public interface OrderService {
    VipOrder queryOrderByNo(String orderNo);
    void closeExpiredOrders();
}
