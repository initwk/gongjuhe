package com.toolbox.service;

import java.util.Map;

public interface PayService {
    Map<String, Object> createOrder(Long userId, int planType, int payType);
    void handleWxCallback(Map<String, String> params);
    void handleAliCallback(Map<String, String> params);
}
