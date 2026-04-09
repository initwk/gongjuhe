package com.toolbox.controller;

import com.toolbox.common.Result;
import com.toolbox.dto.OrderCreateRequest;
import com.toolbox.entity.VipOrder;
import com.toolbox.service.OrderService;
import com.toolbox.service.PayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pay")
public class PayController {

    @Autowired
    private PayService payService;
    @Autowired
    private OrderService orderService;

    @PostMapping("/createOrder")
    public Result<Map<String, Object>> createOrder(@RequestBody @Validated OrderCreateRequest req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> data = payService.createOrder(userId, req.getPlanType(), req.getPayType());
        return Result.ok(data);
    }

    @GetMapping("/queryOrder")
    public Result<Map<String, Object>> queryOrder(@RequestParam String orderNo) {
        VipOrder order = orderService.queryOrderByNo(orderNo);
        if (order == null) return Result.fail("订单不存在");
        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", order.getOrderNo());
        data.put("payStatus", order.getPayStatus());
        data.put("expireTime", order.getExpireTime());
        data.put("amount", order.getAmount());
        return Result.ok(data);
    }

    @PostMapping("/wx/notify")
    public String wxNotify(@RequestBody String body) {
        // 实际项目中解析XML为Map，这里简化处理
        Map<String, String> params = new HashMap<>();
        payService.handleWxCallback(params);
        return "<xml><return_code><![CDATA[SUCCESS]]></return_code></xml>";
    }

    @PostMapping("/ali/notify")
    public String aliNotify(@RequestParam Map<String, String> params) {
        payService.handleAliCallback(params);
        return "success";
    }
}
