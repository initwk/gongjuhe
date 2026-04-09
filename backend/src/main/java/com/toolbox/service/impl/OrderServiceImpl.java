package com.toolbox.service.impl;

import com.toolbox.entity.VipOrder;
import com.toolbox.mapper.VipOrderMapper;
import com.toolbox.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private VipOrderMapper vipOrderMapper;

    @Override
    public VipOrder queryOrderByNo(String orderNo) {
        return vipOrderMapper.selectByOrderNo(orderNo);
    }

    @Override
    public void closeExpiredOrders() {
        List<VipOrder> expired = vipOrderMapper.selectExpiredOrders();
        for (VipOrder order : expired) {
            vipOrderMapper.updatePayStatus(order.getOrderNo(), 3, null, null);
        }
    }
}
